from sleigh_loading_bay.gift import Gift


def print_load(gifts: list[Gift]) -> None:
    total = 0.0
    for g in gifts:
        total += g.kg
        print(g.name + " " + str(g.kg) + "kg")
    if total > 500:
        print("OVERLOAD")
    else:
        print("OK " + str(total))
