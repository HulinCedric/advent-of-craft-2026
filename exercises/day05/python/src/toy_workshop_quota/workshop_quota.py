from toy_workshop_quota.adjustment import Adjustment


def workshops_under_quota(adjustments: list[Adjustment]) -> list[str]:
    under = []
    for a in adjustments:
        if a.units < 50:
            under.append(a.workshop)
    return under
