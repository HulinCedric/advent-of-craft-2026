import random
import sys
from pathlib import Path

NIGHT = [("ordinary", 2), ("combined", 1), ("boundary", 1), ("surprise", 1)]


class Shuffler:
    MASK = (1 << 48) - 1

    def __init__(self, seed: int):
        self._seed = (seed ^ 0x5DEECE66D) & self.MASK

    def _next(self) -> int:
        self._seed = (self._seed * 0x5DEECE66D + 0xB) & self.MASK
        return self._seed >> 17

    def below(self, bound: int) -> int:
        if bound & -bound == bound:
            return (bound * self._next()) >> 31
        while True:
            bits = self._next()
            value = bits % bound
            if bits - value + bound - 1 < 1 << 31:
                return value

    def shuffle(self, items: list[str]) -> None:
        for i in range(len(items), 1, -1):
            j = self.below(i)
            items[i - 1], items[j] = items[j], items[i - 1]


def main(args: list[str]) -> None:
    if len(args) > 1:
        raise SystemExit("Usage: uv run draw.py [night number]")
    night = int(args[0]) if args else random.randrange(1_000_000)
    file = Path(f"night-{night}.md")
    if file.exists():
        print(f"Night {night} is already drawn. Read {file}.")
        return
    shuffler = Shuffler(night)
    page = [f"# Night {night}", "",
            "Five nights from Alberon's cupboard, replayed on today's board. One at a time, in this order."]
    number = 0
    for shelf, count in NIGHT:
        lines = Path("archives", f"{shelf}.txt").read_text(encoding="utf-8").splitlines()
        reports = [line for line in lines if line.strip()]
        shuffler.shuffle(reports)
        for report in reports[:count]:
            logbook, board = report.rsplit("|", 1)
            number += 1
            page += ["", f"## {number}", "", f"Logbook: `{logbook.strip()}`", f"Board: `{board.strip()}`"]
    file.write_text("\n".join(page) + "\n", encoding="utf-8")
    print(f"Night {night}. Read {file}.")


if __name__ == "__main__":
    main(sys.argv[1:])
