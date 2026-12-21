"""Alberon's telemetry. Replays tonight, then a whole winter of nights, and reports.

Usage: python -m water_network.simulation.winter_simulation [10000]
"""

import sys

from water_network.consumer import Consumer, Need
from water_network.simulation.night_report import NightReport
from water_network.simulation.nights import WINTER_SEED, Nights, tonight

RULE = "  -------------------------------------------------------------"


def main(args: list[str]) -> None:
    nights = int(args[0]) if args else 10_000
    show_tonight()
    winter(nights)


def show_tonight() -> None:
    report = NightReport.of(tonight())
    print()
    print("  CHRISTMAS TOWN  |  WATER NETWORK  |  night of 22 December")
    print("  =============================================================")
    print(f"  {'FROST RESERVOIR':<46} {report.network.reservoir_litres:>11,} L")
    print(RULE)
    for consumer in Consumer:
        proposal = next(p for p in report.proposals if p.consumer is consumer)
        delivered = report.result.delivered(consumer)
        priority = f"({proposal.priority.name.lower()})"
        print(
            f"  {consumer.label:<16} {priority:<14} {delivered:>8,} / {proposal.requested_litres:>6,} L   "
            f"{status(consumer, delivered, proposal.requested_litres)}"
        )
    print(RULE)
    print(f"  {'Left in the reservoir':<46} {report.result.remaining_litres:>11,} L")
    print()


def status(consumer: Consumer, delivered: int, requested: int) -> str:
    if delivered >= requested:
        return "[ ok ]"
    return "[DRY!]" if consumer.need is Need.ESSENTIAL else "[ low ]"


def winter(count: int) -> None:
    winter_nights = Nights(WINTER_SEED)
    held = shortages = priority_violations = self_priorities = unexplained = unaccounted_litres = 0

    for _ in range(count):
        report = NightReport.of(winter_nights.next())
        held += report.held
        shortages += report.essential_shortage
        priority_violations += report.discretionary_served_during_shortage
        self_priorities += report.ai_decided_for_others
        if report.unaccounted_litres != 0:
            unexplained += 1
            unaccounted_litres += abs(report.unaccounted_litres)

    print("  WINTER SIMULATION")
    print(RULE)
    line("Simulated nights", count)
    line("Nights the Water Agreement held", held)
    line("Nights with essential needs short", shortages)
    line("Discretionary served before essentials", priority_violations)
    line("Deliveries changed by the AI's own priority", self_priorities)
    line("Nights with unaccounted water", unexplained)
    line("Litres unaccounted for", unaccounted_litres)
    print(RULE)

    if held == count:
        restored()
    else:
        print(f"  {'Water network':<46} {'UNSTABLE':>13}")
        print()


def line(label: str, value: int) -> None:
    print(f"  {label:<46} {value:>13,}")


def restored() -> None:
    print("  Every litre accounted for.")
    print()
    print("  ~~~  WATER NETWORK RESTORED  ~~~")
    print()
    print('  "I went down to the square this morning.')
    print("   Someone had turned the fountain back on.")
    print("   I'd forgotten what it sounded like.\"")
    print("                                          Alberon")
    print()


if __name__ == "__main__":
    main(sys.argv[1:])
