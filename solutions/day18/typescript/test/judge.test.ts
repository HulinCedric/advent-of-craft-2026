// Alberon's judge. It rebuilds last night's registry in a temporary folder, runs your tidy on it
// (`node registry.ts tidy` with your tidy-rules.sql), then checks the result with its own queries.
import { DatabaseSync } from "node:sqlite";
import { execFileSync } from "node:child_process";
import { mkdtempSync, rmSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { afterAll, beforeAll, describe, expect, test } from "vitest";
import { buildWorld } from "../src/world.ts";

const project = join(import.meta.dirname, "..");
let data: string;
let registry: DatabaseSync;

function run(...args: string[]): void {
  execFileSync(process.execPath, ["registry.ts", ...args], {
    cwd: project,
    env: { ...process.env, REGISTRY_DATA: data },
    stdio: "pipe",
  });
}

function scalar(db: DatabaseSync, sql: string): number {
  return (db.prepare(sql).get() as { n: number }).n;
}

beforeAll(() => {
  data = mkdtempSync(join(tmpdir(), "chimney-registry-"));
  run("seed");
  run("tidy");
  registry = new DatabaseSync(join(data, "registry.db"));
  registry.exec(`ATTACH DATABASE '${join(data, "routes.db").replaceAll("'", "''")}' AS routes`);
}, 120_000);

afterAll(() => {
  registry?.close();
  rmSync(data, { recursive: true, force: true });
});

describe("the tidied registry", () => {
  test("tonight's sleigh routes: no flue on a roof is missing from the registry", () => {
    const stuck = scalar(
      registry,
      `SELECT COUNT(*) AS n FROM routes.stop s
         LEFT JOIN (SELECT DISTINCT address, flue FROM chimney WHERE deleted_at IS NULL) c
           ON c.address = s.address AND c.flue = s.flue
        WHERE c.address IS NULL`,
    );
    expect(stuck, "roof stops where Santa would get stuck").toBe(0);
  });

  test("the real duplicates are gone (same address and same flue)", () => {
    const duplicates = scalar(
      registry,
      `SELECT COALESCE(SUM(n - 1), 0) AS n FROM
         (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)`,
    );
    expect(duplicates, "duplicate rows still live").toBe(0);
  });

  test("every chimney of last night's registry can still be brought back", () => {
    const rows = registry
      .prepare("SELECT id, address, flue, status, surveyed_in AS surveyedIn FROM chimney ORDER BY id")
      .all() as { id: number; address: string; flue: string; status: string; surveyedIn: number }[];
    const now = new Map(rows.map((r) => [r.id, r]));
    const original = buildWorld().chimneys;
    const goneForGood = original.filter((c) => {
      const r = now.get(c.id);
      return !r || r.address !== c.address || r.flue !== c.flue || r.status !== c.status || r.surveyedIn !== c.surveyedIn;
    });
    expect(goneForGood.length, "chimneys of last night's registry that are gone for good").toBe(0);
    expect(rows.length, "rows in the registry").toBe(original.length);
  });
});
