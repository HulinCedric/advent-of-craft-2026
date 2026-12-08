from sleigh_loading_bay.gift import Gift

LIMIT_PER_REINDEER_KG = 100


def total_weight(gifts: list[Gift]) -> float:
    return sum(g.kg for g in gifts)


def is_overloaded(total_kg: float, reindeer_count: int) -> bool:
    return total_kg > LIMIT_PER_REINDEER_KG * reindeer_count


def print_load(gifts: list[Gift], reindeer_count: int) -> None:
    for g in gifts:
        print(g.name + " " + str(g.kg) + "kg")

    total = total_weight(gifts)

    verdict = "OVERLOAD" if is_overloaded(total, reindeer_count) else "OK " + str(total)

    print(verdict)
