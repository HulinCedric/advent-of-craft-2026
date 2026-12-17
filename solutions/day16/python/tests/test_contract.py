from datetime import date

import pytest

from elf_payroll.elf import Elf
from elf_payroll.night_shift_payrun import NightShiftPayrun
from elf_payroll.overtime_payrun import OvertimePayrun
from elf_payroll.payout import Refused
from elf_payroll.peak_season_payrun import PeakSeasonPayrun
from elf_payroll.standard_payrun import StandardPayrun
from elf_payroll.week import Week

ANY_WEEK = Week(date(2026, 12, 7))


@pytest.mark.parametrize("payrun", [StandardPayrun(), NightShiftPayrun(), PeakSeasonPayrun(), OvertimePayrun()])
def test_every_run_refuses_an_elf_without_a_valid_contract(payrun):
    no_contract = Elf("e11", "Cocoa", 0, 38, 14, False, False)

    assert payrun.payout_for(no_contract, ANY_WEEK) == Refused("No valid contract for e11")
