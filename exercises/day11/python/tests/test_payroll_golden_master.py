from pathlib import Path

from elf_payroll.night_shift_payrun import NightShiftPayrun
from elf_payroll.overtime_payrun import OvertimePayrun
from elf_payroll.peak_season_payrun import PeakSeasonPayrun
from elf_payroll.standard_payrun import StandardPayrun
from roster import DAY_ELVES, HEAVY_TIMESHEETS, NIGHT_ELVES, PEAK_WEEK

APPROVED = Path(__file__).parent / "payroll.approved.txt"
RECEIVED = Path(__file__).parent / "payroll.received.txt"


def test_payruns_keep_paying_the_same_way():
    out = (
        section("standard", StandardPayrun(), DAY_ELVES)
        + section("night shift", NightShiftPayrun(), NIGHT_ELVES)
        + section("peak season", PeakSeasonPayrun(), DAY_ELVES)
        + section("overtime", OvertimePayrun(), HEAVY_TIMESHEETS)
    )
    verify(out)


def section(title, payrun, elves):
    return f"# {title}\n" + "".join(f"{elf.id} {render(payrun, elf)}\n" for elf in elves)


def render(payrun, elf):
    try:
        pay = payrun.pay(elf, PEAK_WEEK)
        return f"{pay.kind} {pay.amount:.2f}"
    except Exception as refused:
        return f"REFUSED {refused}"


def verify(actual):
    if not APPROVED.exists():
        RECEIVED.write_text(actual, encoding="utf-8", newline="\n")
        raise AssertionError(f"No approved file yet. Review {RECEIVED} and rename it to {APPROVED}")
    approved = APPROVED.read_text(encoding="utf-8").replace("\r\n", "\n")
    if approved != actual:
        RECEIVED.write_text(actual, encoding="utf-8", newline="\n")
    else:
        RECEIVED.unlink(missing_ok=True)
    assert actual == approved
