# The Chimney Registry command line.
#   python registry.py seed                                rebuild last night's registry and tonight's routes in data/
#   python registry.py tidy [--dry-run] [--rules <file>]   apply the rules of tidy-rules.sql
#   python registry.py undo [<run>]                        bring back the rows of one tidy run (default: the latest)
#   python registry.py verify [--restore-check]            replay tonight's sleigh routes
import sys

from chimney_registry.db import open_registry, registry_file
from chimney_registry.seed import seed
from chimney_registry.tidy import tidy, undo_tidy
from chimney_registry.verify import replay_routes, restore_check


def option(args: list[str], name: str) -> str | None:
    return args[args.index(name) + 1] if name in args and args.index(name) + 1 < len(args) else None


def main(args: list[str]) -> int:
    command, rest = (args[0], args[1:]) if args else (None, [])
    if command == "seed":
        seed()
        return 0
    if command == "tidy":
        db = open_registry()
        tidy(db, option(rest, "--rules") or "tidy-rules.sql", "--dry-run" in rest)
        db.close()
        return 0
    if command == "undo":
        db = open_registry()
        undo_tidy(db, rest[0] if rest else None)
        db.close()
        return 0
    if command == "verify":
        db = open_registry()
        routes_ok = replay_routes(db)
        db.close()
        restorable = restore_check(registry_file()) if "--restore-check" in rest else True
        return 0 if routes_ok and restorable else 1
    print("usage: python registry.py seed | tidy [--dry-run] [--rules <file>] | undo [<run>] | verify [--restore-check]")
    return 1 if command else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
