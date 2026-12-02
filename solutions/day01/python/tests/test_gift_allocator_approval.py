"""Approval test: the allocator's behavior must match the approved baseline
(test_gift_allocator_approval.test_allocation_matches_approved_baseline.approved.txt,
next to this file).

The baseline was captured from the LEGACY code before the refactor. If this
test fails, you changed behavior, even if the change "looks like a fix."
"""

from approvaltests import verify

from gift_allocation.gift_allocator import GiftAllocator

allocator = GiftAllocator()


def line(name: str, age: int, nice: bool) -> str:
    return f"{name},{age},{str(nice).lower()} -> {allocator.allocate(name, age, nice)}\n"


def test_allocation_matches_approved_baseline():
    report = ""

    report += line("Carol", 20, False)  # base: naughty adult
    report += line("Alice", 20, True)  # nice: +2
    report += line("Carol", 12, False)  # under 13: +1
    report += line("Carol", 13, False)  # 13: no bonus (the comment says 18)
    report += line("Timmy", 20, False)  # Timmy: doubled
    report += line("Timmy", 8, True)  # doubled BEFORE the little-nice bonus
    report += line("Emma", 8, True)  # nice and under 10: +1
    report += line("Emma", 12, True)  # ...and nice at 12
    report += f"TOTAL|{GiftAllocator.total_gifts()}\n"

    verify(report)
