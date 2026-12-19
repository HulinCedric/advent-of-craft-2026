import { DatabaseSync } from "node:sqlite";
import { mkdirSync, rmSync } from "node:fs";
import { CHIMNEY_SCHEMA, count, dataDir, registryFile, routesFile } from "./db.ts";
import { buildWorld, type ChimneyRow } from "./world.ts";

export function writeChimneys(db: DatabaseSync, chimneys: ChimneyRow[]): void {
  db.exec(CHIMNEY_SCHEMA);
  const insert = db.prepare(
    "INSERT INTO chimney (id, address, flue, status, surveyed_in) VALUES (?, ?, ?, ?, ?)",
  );
  db.exec("BEGIN");
  for (const c of chimneys) insert.run(c.id, c.address, c.flue, c.status, c.surveyedIn);
  db.exec("COMMIT");
}

export function seed(): void {
  mkdirSync(dataDir(), { recursive: true });
  rmSync(registryFile(), { force: true });
  rmSync(routesFile(), { force: true });

  const world = buildWorld();

  const registry = new DatabaseSync(registryFile());
  writeChimneys(registry, world.chimneys);
  registry.close();

  const routes = new DatabaseSync(routesFile());
  routes.exec(
    "CREATE TABLE stop (route TEXT NOT NULL, seq INTEGER NOT NULL, address TEXT NOT NULL, flue TEXT NOT NULL)",
  );
  const insert = routes.prepare("INSERT INTO stop (route, seq, address, flue) VALUES (?, ?, ?, ?)");
  routes.exec("BEGIN");
  for (const s of world.stops) insert.run(s.route, s.seq, s.address, s.flue);
  routes.exec("COMMIT");
  routes.close();

  console.log(`Registry restored: ${count(world.chimneys.length)} chimneys in ${registryFile()}`);
  console.log(`Tonight's routes: ${count(world.stops.length)} roof stops in ${routesFile()}`);
}
