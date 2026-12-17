use std::fs;

use rusqlite::{Connection, params};

use crate::db::{CHIMNEY_SCHEMA, count, data_dir, registry_file, routes_file};
use crate::world::{ChimneyRow, build_world};

pub fn write_chimneys(db: &Connection, chimneys: &[ChimneyRow]) -> rusqlite::Result<()> {
    db.execute_batch(CHIMNEY_SCHEMA)?;
    db.execute_batch("BEGIN")?;
    {
        let mut insert =
            db.prepare("INSERT INTO chimney (id, address, flue, status, surveyed_in) VALUES (?, ?, ?, ?, ?)")?;
        for c in chimneys {
            insert.execute(params![c.id, c.address, c.flue, c.status, c.surveyed_in])?;
        }
    }
    db.execute_batch("COMMIT")
}

pub fn seed() -> Result<(), Box<dyn std::error::Error>> {
    fs::create_dir_all(data_dir())?;
    let _ = fs::remove_file(registry_file());
    let _ = fs::remove_file(routes_file());

    let world = build_world();

    let registry = Connection::open(registry_file())?;
    write_chimneys(&registry, &world.chimneys)?;
    drop(registry);

    let routes = Connection::open(routes_file())?;
    routes.execute_batch(
        "CREATE TABLE stop (route TEXT NOT NULL, seq INTEGER NOT NULL, address TEXT NOT NULL, flue TEXT NOT NULL)",
    )?;
    routes.execute_batch("BEGIN")?;
    {
        let mut insert = routes.prepare("INSERT INTO stop (route, seq, address, flue) VALUES (?, ?, ?, ?)")?;
        for s in &world.stops {
            insert.execute(params![s.route, s.seq, s.address, s.flue])?;
        }
    }
    routes.execute_batch("COMMIT")?;
    drop(routes);

    println!(
        "Registry restored: {} chimneys in {}",
        count(world.chimneys.len() as i64),
        registry_file().display()
    );
    println!(
        "Tonight's routes: {} roof stops in {}",
        count(world.stops.len() as i64),
        routes_file().display()
    );
    Ok(())
}
