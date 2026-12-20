import type { DatabaseSync } from "node:sqlite";

export function initializeSchema(database: DatabaseSync): void {
  database.exec(`
    CREATE TABLE IF NOT EXISTS zones (
      id TEXT PRIMARY KEY,
      name TEXT NOT NULL,
      requested_litres INTEGER NOT NULL,
      priority INTEGER NOT NULL
    );
    CREATE TABLE IF NOT EXISTS allocations (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      zone_id TEXT NOT NULL,
      zone_name TEXT NOT NULL,
      litres INTEGER NOT NULL,
      priority INTEGER NOT NULL
    );
  `);
}
