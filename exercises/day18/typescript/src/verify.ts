import { DatabaseSync } from "node:sqlite";
import { count, routesFile } from "./db.ts";
import { writeChimneys } from "./seed.ts";
import { buildWorld } from "./world.ts";

interface RouteResult {
  route: string;
  stops: number;
  stuck: number;
}

const quote = (path: string) => `'${path.replaceAll("'", "''")}'`;

// The sleigh lands on every roof of its route and checks each flue it sees against the registry.
// A BRICKED flue is skipped. A flue the registry does not know is tried, and Santa gets stuck in it.
export function replayRoutes(db: DatabaseSync): boolean {
  db.exec(`ATTACH DATABASE ${quote(routesFile())} AS routes`);
  try {
    const known = `(SELECT address, flue FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)`;
    const results = db
      .prepare(
        `SELECT s.route AS route, COUNT(*) AS stops, SUM(k.address IS NULL) AS stuck
           FROM routes.stop s LEFT JOIN ${known} k ON k.address = s.address AND k.flue = s.flue
          GROUP BY s.route ORDER BY s.route`,
      )
      .all() as unknown as RouteResult[];
    const examples = db
      .prepare(
        `SELECT s.address AS address, s.flue AS flue
           FROM routes.stop s LEFT JOIN ${known} k ON k.address = s.address AND k.flue = s.flue
          WHERE k.address IS NULL ORDER BY s.route, s.seq LIMIT 5`,
      )
      .all() as { address: string; flue: string }[];

    const total = results.reduce((n, r) => n + r.stops, 0);
    console.log(`Replaying tonight's routes (${results.length} routes, ${count(total)} roof stops)`);
    for (const r of results) {
      const verdict = r.stuck === 0 ? "OK" : `STUCK in ${count(r.stuck)} chimneys`;
      console.log(`  route ${r.route.padEnd(10)} ${count(r.stops).padStart(8)} stops   ${verdict}`);
    }
    for (const e of examples) {
      console.log(`  stuck: ${e.address}: flue ${e.flue} is on the roof, not in the registry`);
    }

    const duplicates = (
      db
        .prepare(
          `SELECT COALESCE(SUM(n - 1), 0) AS n FROM
             (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue HAVING COUNT(*) > 1)`,
        )
        .get() as { n: number }
    ).n;
    console.log(`duplicates left (same address + same flue): ${count(duplicates)}`);

    return results.every((r) => r.stuck === 0);
  } finally {
    db.exec("DETACH DATABASE routes");
  }
}

// Last night's registry is rebuilt in memory and compared with this one, ignoring deleted_at.
export function restoreCheck(registryPath: string): boolean {
  const original = new DatabaseSync(":memory:");
  writeChimneys(original, buildWorld().chimneys);
  original.exec(`ATTACH DATABASE ${quote(registryPath)} AS current`);
  const columns = "id, address, flue, status, surveyed_in";
  const difference = (from: string, minus: string) =>
    (
      original
        .prepare(`SELECT COUNT(*) AS n FROM (SELECT ${columns} FROM ${from}.chimney EXCEPT SELECT ${columns} FROM ${minus}.chimney)`)
        .get() as { n: number }
    ).n;
  const missing = difference("main", "current");
  const extra = difference("current", "main");
  original.close();

  if (missing === 0 && extra === 0) {
    console.log("restore check: every chimney of last night's registry can be brought back");
    return true;
  }
  console.log(`restore check: ${count(missing)} chimneys of last night's registry are gone for good`);
  if (extra > 0) console.log(`restore check: ${count(extra)} rows were not in last night's registry`);
  return false;
}
