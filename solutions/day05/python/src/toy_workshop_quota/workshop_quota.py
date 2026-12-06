from collections import defaultdict

from toy_workshop_quota.adjustment import Adjustment

QUOTA = 50


def workshops_under_quota(adjustments: list[Adjustment]) -> list[str]:
    totals: dict[str, int] = defaultdict(int)
    for a in adjustments:
        totals[a.workshop] += a.units
    return sorted(workshop for workshop, total in totals.items() if total < QUOTA)
