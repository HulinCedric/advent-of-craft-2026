import re
import sqlite3
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path

from .db import count

_RULE_HEADER = re.compile(r"^--\s*rule:\s*(.+)$")


@dataclass
class Rule:
    name: str
    sql: str = ""


@dataclass
class PlannedRule:
    rule: Rule
    ids: list[int]


def load_rules(file: str) -> list[Rule]:
    rules: list[Rule] = []
    for line in Path(file).read_text(encoding="utf-8").splitlines():
        header = _RULE_HEADER.match(line)
        if header:
            rules.append(Rule(header.group(1).strip()))
        elif rules and not line.strip().startswith("--"):
            rules[-1].sql += line + "\n"
    return [r for r in rules if r.sql.strip()]


# Only live rows can be tidied: rows already marked with deleted_at are skipped.
def plan_tidy(db: sqlite3.Connection, rules: list[Rule]) -> list[PlannedRule]:
    plan = []
    for rule in rules:
        sql = re.sub(r";\s*$", "", rule.sql.strip())
        rows = db.execute(
            f"SELECT r.id FROM ({sql}) r JOIN chimney c ON c.id = r.id WHERE c.deleted_at IS NULL ORDER BY r.id"
        ).fetchall()
        plan.append(PlannedRule(rule, list(dict.fromkeys(id for (id,) in rows))))
    return plan


def print_plan(db: sqlite3.Connection, plan: list[PlannedRule]) -> list[int]:
    db.execute("DROP TABLE IF EXISTS temp.tidy_plan")
    db.execute("CREATE TEMP TABLE tidy_plan (id INTEGER PRIMARY KEY)")
    db.executemany("INSERT OR IGNORE INTO temp.tidy_plan (id) VALUES (?)", ((id,) for p in plan for id in p.ids))

    for planned in plan:
        print(f"  {planned.rule.name:<48} {'-' + count(len(planned.ids)):>9}")
        for id in planned.ids[:3]:
            address, flue, status = db.execute(
                "SELECT address, flue, status FROM chimney WHERE id = ?", (id,)
            ).fetchone()
            left = [
                f
                for (f,) in db.execute(
                    """SELECT flue FROM chimney WHERE address = ? AND deleted_at IS NULL
                         AND id NOT IN (SELECT id FROM temp.tidy_plan) ORDER BY flue""",
                    (address,),
                )
            ]
            context = f"stays at this address: flue {', '.join(left)}" if left else "nothing left at this address"
            print(f"      #{id}  {address}  flue {flue}  {status}   ({context})")

    (total,) = db.execute("SELECT COUNT(*) FROM temp.tidy_plan").fetchone()
    (live,) = db.execute("SELECT COUNT(*) FROM chimney WHERE deleted_at IS NULL").fetchone()
    print(f"  {'TOTAL':<48} {'-' + count(total):>9}")
    print(f"  live chimneys: {count(live)} -> {count(live - total)}")

    return [id for (id,) in db.execute("SELECT id FROM temp.tidy_plan ORDER BY id")]


def apply_tidy(db: sqlite3.Connection, ids: list[int]) -> str:
    run = f"tidy-{datetime.now(timezone.utc).isoformat(timespec='milliseconds').replace('+00:00', 'Z')}"
    db.execute("BEGIN")
    db.executemany(
        "UPDATE chimney SET deleted_at = ? WHERE id = ? AND deleted_at IS NULL", ((run, id) for id in ids)
    )
    db.execute("COMMIT")
    print(f"tidied {count(len(ids))} chimneys (run {run})")
    print(f"undo with: python registry.py undo {run}")
    return run


def undo_tidy(db: sqlite3.Connection, run: str | None = None) -> None:
    target = run or db.execute("SELECT MAX(deleted_at) FROM chimney").fetchone()[0]
    if not target:
        print("Nothing to undo.")
        return
    changes = db.execute("UPDATE chimney SET deleted_at = NULL WHERE deleted_at = ?", (target,)).rowcount
    print(f"undid {target}: {count(changes)} chimneys are back")


def tidy(db: sqlite3.Connection, rules_file: str, dry_run: bool) -> None:
    rules = load_rules(rules_file)
    if not rules:
        print(f"No rules in {rules_file}: nothing to tidy.")
        return
    print(f"registry tidy{' --dry-run' if dry_run else ''}  ({rules_file})")
    ids = print_plan(db, plan_tidy(db, rules))
    if dry_run:
        print("dry run: nothing was changed")
        return
    apply_tidy(db, ids)
