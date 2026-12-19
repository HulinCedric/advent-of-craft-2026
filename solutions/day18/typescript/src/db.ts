import { DatabaseSync } from "node:sqlite";
import { existsSync } from "node:fs";
import { join } from "node:path";

export function dataDir(): string {
  return process.env.REGISTRY_DATA ?? join(process.cwd(), "data");
}

export const registryFile = () => join(dataDir(), "registry.db");
export const routesFile = () => join(dataDir(), "routes.db");

export const CHIMNEY_SCHEMA = `
  CREATE TABLE chimney (
    id          INTEGER PRIMARY KEY,
    address     TEXT    NOT NULL,
    flue        TEXT    NOT NULL,
    status      TEXT    NOT NULL,
    surveyed_in INTEGER NOT NULL,
    deleted_at  TEXT
  );
`;

export function openRegistry(): DatabaseSync {
  if (!existsSync(registryFile())) {
    throw new Error(`No registry in ${dataDir()}. Run "node registry.ts seed" first.`);
  }
  return new DatabaseSync(registryFile());
}

export function count(n: number): string {
  return n.toLocaleString("en-US");
}
