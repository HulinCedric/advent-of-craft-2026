use std::fs;

use rusqlite::{Connection, params};

use crate::db::count;

pub struct Rule {
    pub name: String,
    pub sql: String,
}

pub struct PlannedRule {
    pub rule: Rule,
    pub ids: Vec<i64>,
}

pub fn load_rules(file: &str) -> std::io::Result<Vec<Rule>> {
    let mut rules: Vec<Rule> = Vec::new();
    for line in fs::read_to_string(file)?.lines() {
        let header = line
            .strip_prefix("--")
            .map(str::trim_start)
            .and_then(|rest| rest.strip_prefix("rule:"))
            .map(str::trim)
            .filter(|name| !name.is_empty());
        if let Some(name) = header {
            rules.push(Rule { name: name.to_string(), sql: String::new() });
        } else if let Some(current) = rules.last_mut()
            && !line.trim().starts_with("--")
        {
            current.sql.push_str(line);
            current.sql.push('\n');
        }
    }
    rules.retain(|r| !r.sql.trim().is_empty());
    Ok(rules)
}

// Only live rows can be tidied: rows already marked with deleted_at are skipped.
pub fn plan_tidy(db: &Connection, rules: Vec<Rule>) -> rusqlite::Result<Vec<PlannedRule>> {
    rules
        .into_iter()
        .map(|rule| {
            let sql = rule.sql.trim().trim_end_matches(|c: char| c == ';' || c.is_whitespace());
            let mut ids: Vec<i64> = db
                .prepare(&format!(
                    "SELECT r.id FROM ({sql}) r JOIN chimney c ON c.id = r.id WHERE c.deleted_at IS NULL ORDER BY r.id"
                ))?
                .query_map([], |row| row.get(0))?
                .collect::<Result<_, _>>()?;
            ids.dedup();
            Ok(PlannedRule { rule, ids })
        })
        .collect()
}

pub fn print_plan(db: &Connection, plan: &[PlannedRule]) -> rusqlite::Result<Vec<i64>> {
    db.execute_batch("DROP TABLE IF EXISTS temp.tidy_plan; CREATE TEMP TABLE tidy_plan (id INTEGER PRIMARY KEY)")?;
    {
        let mut add = db.prepare("INSERT OR IGNORE INTO temp.tidy_plan (id) VALUES (?)")?;
        for p in plan {
            for id in &p.ids {
                add.execute([id])?;
            }
        }
    }

    let mut sample = db.prepare("SELECT address, flue, status FROM chimney WHERE id = ?")?;
    let mut stays = db.prepare(
        "SELECT flue FROM chimney WHERE address = ? AND deleted_at IS NULL
           AND id NOT IN (SELECT id FROM temp.tidy_plan) ORDER BY flue",
    )?;

    for PlannedRule { rule, ids } in plan {
        println!("  {:<48} {:>9}", rule.name, format!("-{}", count(ids.len() as i64)));
        for id in ids.iter().take(3) {
            let (address, flue, status): (String, String, String) =
                sample.query_row([id], |row| Ok((row.get(0)?, row.get(1)?, row.get(2)?)))?;
            let left: Vec<String> = stays.query_map([&address], |row| row.get(0))?.collect::<Result<_, _>>()?;
            let context = if left.is_empty() {
                "nothing left at this address".to_string()
            } else {
                format!("stays at this address: flue {}", left.join(", "))
            };
            println!("      #{id}  {address}  flue {flue}  {status}   ({context})");
        }
    }

    let total: i64 = db.query_row("SELECT COUNT(*) FROM temp.tidy_plan", [], |row| row.get(0))?;
    let live: i64 = db.query_row("SELECT COUNT(*) FROM chimney WHERE deleted_at IS NULL", [], |row| row.get(0))?;
    println!("  {:<48} {:>9}", "TOTAL", format!("-{}", count(total)));
    println!("  live chimneys: {} -> {}", count(live), count(live - total));

    db.prepare("SELECT id FROM temp.tidy_plan ORDER BY id")?
        .query_map([], |row| row.get(0))?
        .collect()
}

pub fn apply_tidy(db: &Connection, ids: &[i64]) -> rusqlite::Result<String> {
    let run: String = db.query_row("SELECT 'tidy-' || strftime('%Y-%m-%dT%H:%M:%fZ', 'now')", [], |row| row.get(0))?;
    db.execute_batch("BEGIN")?;
    {
        let mut mark = db.prepare("UPDATE chimney SET deleted_at = ? WHERE id = ? AND deleted_at IS NULL")?;
        for id in ids {
            mark.execute(params![run, id])?;
        }
    }
    db.execute_batch("COMMIT")?;
    println!("tidied {} chimneys (run {run})", count(ids.len() as i64));
    println!("undo with: cargo run -- undo {run}");
    Ok(run)
}

pub fn undo_tidy(db: &Connection, run: Option<&str>) -> rusqlite::Result<()> {
    let target: Option<String> = match run {
        Some(run) => Some(run.to_string()),
        None => db.query_row("SELECT MAX(deleted_at) FROM chimney", [], |row| row.get(0))?,
    };
    let Some(target) = target else {
        println!("Nothing to undo.");
        return Ok(());
    };
    let changes = db.execute("UPDATE chimney SET deleted_at = NULL WHERE deleted_at = ?", [&target])?;
    println!("undid {target}: {} chimneys are back", count(changes as i64));
    Ok(())
}

pub fn tidy(db: &Connection, rules_file: &str, dry_run: bool) -> Result<(), Box<dyn std::error::Error>> {
    let rules = load_rules(rules_file)?;
    if rules.is_empty() {
        println!("No rules in {rules_file}: nothing to tidy.");
        return Ok(());
    }
    println!("registry tidy{}  ({rules_file})", if dry_run { " --dry-run" } else { "" });
    let ids = print_plan(db, &plan_tidy(db, rules)?)?;
    if dry_run {
        println!("dry run: nothing was changed");
        return Ok(());
    }
    apply_tidy(db, &ids)?;
    Ok(())
}
