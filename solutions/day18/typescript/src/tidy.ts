import { DatabaseSync } from "node:sqlite";
import { readFileSync } from "node:fs";
import { count } from "./db.ts";

export interface Rule {
  name: string;
  sql: string;
}

export interface PlannedRule {
  rule: Rule;
  ids: number[];
}

export function loadRules(file: string): Rule[] {
  const rules: Rule[] = [];
  let current: Rule | undefined;
  for (const line of readFileSync(file, "utf8").split(/\r?\n/)) {
    const header = line.match(/^--\s*rule:\s*(.+)$/);
    if (header) {
      current = { name: header[1].trim(), sql: "" };
      rules.push(current);
    } else if (current && !line.trim().startsWith("--")) {
      current.sql += line + "\n";
    }
  }
  return rules.filter((r) => r.sql.trim() !== "");
}

// Only live rows can be tidied: rows already marked with deleted_at are skipped.
export function planTidy(db: DatabaseSync, rules: Rule[]): PlannedRule[] {
  return rules.map((rule) => {
    const sql = rule.sql.trim().replace(/;\s*$/, "");
    const rows = db
      .prepare(
        `SELECT r.id AS id FROM (${sql}) r JOIN chimney c ON c.id = r.id WHERE c.deleted_at IS NULL ORDER BY r.id`,
      )
      .all() as { id: number }[];
    return { rule, ids: [...new Set(rows.map((r) => r.id))] };
  });
}

export function printPlan(db: DatabaseSync, plan: PlannedRule[]): number[] {
  db.exec("DROP TABLE IF EXISTS temp.tidy_plan; CREATE TEMP TABLE tidy_plan (id INTEGER PRIMARY KEY)");
  const add = db.prepare("INSERT OR IGNORE INTO temp.tidy_plan (id) VALUES (?)");
  for (const p of plan) for (const id of p.ids) add.run(id);

  const sample = db.prepare("SELECT id, address, flue, status FROM chimney WHERE id = ?");
  const stays = db.prepare(
    `SELECT flue FROM chimney WHERE address = ? AND deleted_at IS NULL
       AND id NOT IN (SELECT id FROM temp.tidy_plan) ORDER BY flue`,
  );

  for (const { rule, ids } of plan) {
    console.log(`  ${rule.name.padEnd(48)} ${("-" + count(ids.length)).padStart(9)}`);
    for (const id of ids.slice(0, 3)) {
      const row = sample.get(id) as { id: number; address: string; flue: string; status: string };
      const left = (stays.all(row.address) as { flue: string }[]).map((s) => s.flue);
      const context =
        left.length === 0 ? "nothing left at this address" : `stays at this address: flue ${left.join(", ")}`;
      console.log(`      #${row.id}  ${row.address}  flue ${row.flue}  ${row.status}   (${context})`);
    }
  }

  const total = (db.prepare("SELECT COUNT(*) AS n FROM temp.tidy_plan").get() as { n: number }).n;
  const live = (db.prepare("SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL").get() as { n: number }).n;
  console.log(`  ${"TOTAL".padEnd(48)} ${("-" + count(total)).padStart(9)}`);
  console.log(`  live chimneys: ${count(live)} -> ${count(live - total)}`);

  return (db.prepare("SELECT id FROM temp.tidy_plan ORDER BY id").all() as { id: number }[]).map((r) => r.id);
}

export function applyTidy(db: DatabaseSync, ids: number[]): string {
  const run = `tidy-${new Date().toISOString()}`;
  const mark = db.prepare("UPDATE chimney SET deleted_at = ? WHERE id = ? AND deleted_at IS NULL");
  db.exec("BEGIN");
  for (const id of ids) mark.run(run, id);
  db.exec("COMMIT");
  console.log(`tidied ${count(ids.length)} chimneys (run ${run})`);
  console.log(`undo with: node registry.ts undo ${run}`);
  return run;
}

export function undoTidy(db: DatabaseSync, run?: string): void {
  const target =
    run ?? (db.prepare("SELECT MAX(deleted_at) AS run FROM chimney").get() as { run: string | null }).run;
  if (!target) {
    console.log("Nothing to undo.");
    return;
  }
  const result = db.prepare("UPDATE chimney SET deleted_at = NULL WHERE deleted_at = ?").run(target);
  console.log(`undid ${target}: ${count(Number(result.changes))} chimneys are back`);
}

export function tidy(db: DatabaseSync, rulesFile: string, dryRun: boolean): void {
  const rules = loadRules(rulesFile);
  if (rules.length === 0) {
    console.log(`No rules in ${rulesFile}: nothing to tidy.`);
    return;
  }
  console.log(`registry tidy${dryRun ? " --dry-run" : ""}  (${rulesFile})`);
  const ids = printPlan(db, planTidy(db, rules));
  if (dryRun) {
    console.log("dry run: nothing was changed");
    return;
  }
  applyTidy(db, ids);
}
