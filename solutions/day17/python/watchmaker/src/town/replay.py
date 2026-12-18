import sys
from pathlib import Path

from town.archive.report import Report
from town.history import ledger_export


def main(args: list[str] | None = None) -> None:
    options = list(sys.argv[1:] if args is None else args)
    ledger = "--ledger" in options
    if ledger:
        options.remove("--ledger")
    if len(options) != 1:
        raise SystemExit('Use replay <file> or "<report>", optionally with --ledger')
    source = options[0]
    lines = [source] if "|" in source else Path(source).read_text(encoding="utf-8").splitlines()
    for line in lines:
        if not line.strip() or line.startswith("#"):
            continue
        report = Report.parse(line)
        print(f"{report.id}  {report.station.name}  {report.replay()}")
        if ledger:
            ledger_export.write(report.run().ledger(), sys.stdout)


if __name__ == "__main__":
    main()
