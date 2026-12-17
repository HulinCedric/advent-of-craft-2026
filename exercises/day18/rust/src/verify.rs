use std::path::Path;

use rusqlite::Connection;

use crate::db::{count, routes_file};
use crate::seed::write_chimneys;
use crate::world::build_world;

fn quote(path: &Path) -> String {
    format!("'{}'", path.display().to_string().replace('\'', "''"))
}

// The sleigh lands on every roof of its route and checks each flue it sees against the registry.
// A BRICKED flue is skipped. A flue the registry does not know is tried, and Santa gets stuck in it.
pub fn replay_routes(db: &Connection) -> rusqlite::Result<bool> {
    db.execute_batch(&format!("ATTACH DATABASE {} AS routes", quote(&routes_file())))?;
    let result = replay(db);
    db.execute_batch("DETACH DATABASE routes")?;
    result
}

fn replay(db: &Connection) -> rusqlite::Result<bool> {
    let known = "(SELECT address, flue FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)";
    let results: Vec<(String, i64, i64)> = db
        .prepare(&format!(
            "SELECT s.route, COUNT(*), SUM(k.address IS NULL)
               FROM routes.stop s LEFT JOIN {known} k ON k.address = s.address AND k.flue = s.flue
              GROUP BY s.route ORDER BY s.route"
        ))?
        .query_map([], |row| Ok((row.get(0)?, row.get(1)?, row.get(2)?)))?
        .collect::<Result<_, _>>()?;
    let examples: Vec<(String, String)> = db
        .prepare(&format!(
            "SELECT s.address, s.flue
               FROM routes.stop s LEFT JOIN {known} k ON k.address = s.address AND k.flue = s.flue
              WHERE k.address IS NULL ORDER BY s.route, s.seq LIMIT 5"
        ))?
        .query_map([], |row| Ok((row.get(0)?, row.get(1)?)))?
        .collect::<Result<_, _>>()?;

    let total: i64 = results.iter().map(|(_, stops, _)| stops).sum();
    println!("Replaying tonight's routes ({} routes, {} roof stops)", results.len(), count(total));
    for (route, stops, stuck) in &results {
        let verdict = if *stuck == 0 { "OK".to_string() } else { format!("STUCK in {} chimneys", count(*stuck)) };
        println!("  route {route:<10} {:>8} stops   {verdict}", count(*stops));
    }
    for (address, flue) in &examples {
        println!("  stuck: {address}: flue {flue} is on the roof, not in the registry");
    }

    let duplicates: i64 = db.query_row(
        "SELECT COALESCE(SUM(n - 1), 0) FROM
           (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue HAVING COUNT(*) > 1)",
        [],
        |row| row.get(0),
    )?;
    println!("duplicates left (same address + same flue): {}", count(duplicates));

    Ok(results.iter().all(|(_, _, stuck)| *stuck == 0))
}

// Last night's registry is rebuilt in memory and compared with this one, ignoring deleted_at.
pub fn restore_check(registry_path: &Path) -> rusqlite::Result<bool> {
    let original = Connection::open_in_memory()?;
    write_chimneys(&original, &build_world().chimneys)?;
    original.execute_batch(&format!("ATTACH DATABASE {} AS current", quote(registry_path)))?;
    let columns = "id, address, flue, status, surveyed_in";
    let difference = |from: &str, minus: &str| -> rusqlite::Result<i64> {
        original.query_row(
            &format!(
                "SELECT COUNT(*) FROM (SELECT {columns} FROM {from}.chimney EXCEPT SELECT {columns} FROM {minus}.chimney)"
            ),
            [],
            |row| row.get(0),
        )
    };
    let missing = difference("main", "current")?;
    let extra = difference("current", "main")?;

    if missing == 0 && extra == 0 {
        println!("restore check: every chimney of last night's registry can be brought back");
        return Ok(true);
    }
    println!("restore check: {} chimneys of last night's registry are gone for good", count(missing));
    if extra > 0 {
        println!("restore check: {} rows were not in last night's registry", count(extra));
    }
    Ok(false)
}
