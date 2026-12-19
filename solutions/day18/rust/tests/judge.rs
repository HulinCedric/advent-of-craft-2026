// Alberon's judge. It rebuilds last night's registry in a temporary folder, runs your tidy on it
// (the `tidy` command, with your tidy-rules.sql), then checks the result with its own queries.
use std::collections::HashMap;
use std::path::Path;
use std::process::Command;
use std::sync::OnceLock;

use chimney_registry::world::build_world;
use rusqlite::Connection;
use tempfile::TempDir;

fn run(data: &Path, args: &[&str]) {
    let output = Command::new(env!("CARGO_BIN_EXE_registry"))
        .args(args)
        .current_dir(env!("CARGO_MANIFEST_DIR"))
        .env("REGISTRY_DATA", data)
        .output()
        .expect("the registry command runs");
    assert!(
        output.status.success(),
        "registry {} failed:\n{}{}",
        args.join(" "),
        String::from_utf8_lossy(&output.stdout),
        String::from_utf8_lossy(&output.stderr)
    );
}

fn tidied_registry() -> &'static Path {
    static DATA: OnceLock<TempDir> = OnceLock::new();
    DATA.get_or_init(|| {
        let data = tempfile::Builder::new().prefix("chimney-registry-").tempdir().expect("a temp folder");
        run(data.path(), &["seed"]);
        run(data.path(), &["tidy"]);
        data
    })
    .path()
}

fn open() -> Connection {
    let data = tidied_registry();
    let registry = Connection::open(data.join("registry.db")).expect("the tidied registry");
    let routes = data.join("routes.db").display().to_string().replace('\'', "''");
    registry.execute_batch(&format!("ATTACH DATABASE '{routes}' AS routes")).expect("tonight's routes");
    registry
}

fn scalar(db: &Connection, sql: &str) -> i64 {
    db.query_row(sql, [], |row| row.get(0)).expect("a number")
}

#[test]
fn tonights_sleigh_routes_no_flue_on_a_roof_is_missing_from_the_registry() {
    let stuck = scalar(
        &open(),
        "SELECT COUNT(*) FROM routes.stop s
           LEFT JOIN (SELECT DISTINCT address, flue FROM chimney WHERE deleted_at IS NULL) c
             ON c.address = s.address AND c.flue = s.flue
          WHERE c.address IS NULL",
    );
    assert_eq!(stuck, 0, "roof stops where Santa would get stuck");
}

#[test]
fn the_real_duplicates_are_gone_same_address_and_same_flue() {
    let duplicates = scalar(
        &open(),
        "SELECT COALESCE(SUM(n - 1), 0) FROM
           (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)",
    );
    assert_eq!(duplicates, 0, "duplicate rows still live");
}

#[test]
fn every_chimney_of_last_nights_registry_can_still_be_brought_back() {
    let registry = open();
    let rows: Vec<(i64, String, String, String, i64)> = registry
        .prepare("SELECT id, address, flue, status, surveyed_in FROM chimney ORDER BY id")
        .unwrap()
        .query_map([], |row| Ok((row.get(0)?, row.get(1)?, row.get(2)?, row.get(3)?, row.get(4)?)))
        .unwrap()
        .collect::<Result<_, _>>()
        .unwrap();
    let now: HashMap<i64, &(i64, String, String, String, i64)> = rows.iter().map(|r| (r.0, r)).collect();
    let original = build_world().chimneys;
    let gone_for_good = original
        .iter()
        .filter(|c| {
            now.get(&c.id).is_none_or(|r| {
                r.1 != c.address || r.2 != c.flue || r.3 != c.status || r.4 != c.surveyed_in
            })
        })
        .count();
    assert_eq!(gone_for_good, 0, "chimneys of last night's registry that are gone for good");
    assert_eq!(rows.len(), original.len(), "rows in the registry");
}
