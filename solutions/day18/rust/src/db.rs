use std::env;
use std::path::PathBuf;

use rusqlite::Connection;

pub fn data_dir() -> PathBuf {
    match env::var_os("REGISTRY_DATA") {
        Some(dir) if !dir.is_empty() => PathBuf::from(dir),
        _ => env::current_dir().expect("current folder").join("data"),
    }
}

pub fn registry_file() -> PathBuf {
    data_dir().join("registry.db")
}

pub fn routes_file() -> PathBuf {
    data_dir().join("routes.db")
}

pub const CHIMNEY_SCHEMA: &str = "
  CREATE TABLE chimney (
    id          INTEGER PRIMARY KEY,
    address     TEXT    NOT NULL,
    flue        TEXT    NOT NULL,
    status      TEXT    NOT NULL,
    surveyed_in INTEGER NOT NULL,
    deleted_at  TEXT
  );
";

pub fn open_registry() -> Result<Connection, String> {
    if !registry_file().exists() {
        return Err(format!(
            "No registry in {}. Run \"cargo run -- seed\" first.",
            data_dir().display()
        ));
    }
    Connection::open(registry_file()).map_err(|e| e.to_string())
}

pub fn count(n: i64) -> String {
    let digits = n.unsigned_abs().to_string();
    let mut grouped = String::new();
    for (i, digit) in digits.chars().enumerate() {
        if i > 0 && (digits.len() - i) % 3 == 0 {
            grouped.push(',');
        }
        grouped.push(digit);
    }
    if n < 0 { format!("-{grouped}") } else { grouped }
}
