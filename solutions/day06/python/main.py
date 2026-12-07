import re
import sys

from ration_calculator import daily_ration_litres
from roster import load_roster
from tank import Tank


def main(args: list[str]) -> int:
    if len(args) != 2:
        print("ERROR: usage: ration <elf name> <workshop stock in litres>")
        return 1
    name, stock = args
    elves, workshops = load_roster()
    elf = next((e for e in elves if e.name.casefold() == name.casefold()), None)
    if elf is None:
        print(f"ERROR: unknown elf {name}")
        return 1
    try:
        if not re.fullmatch(r"[+-]?\d+", stock) or not -(2**31) <= int(stock) < 2**31:
            raise ValueError(f'For input string: "{stock}"')
        workshop = workshops[elf.workshop]
        tank = Tank(workshop.capacity_litres, int(stock))
        ration = daily_ration_litres(elf, workshop, tank)
        print(f"{ration:.1f}")
    except ValueError as error:
        print(f"ERROR: {error}")
        return 1
    return 0


if __name__ == "__main__":
    sys.stdout.reconfigure(newline="\n")
    sys.exit(main(sys.argv[1:]))
