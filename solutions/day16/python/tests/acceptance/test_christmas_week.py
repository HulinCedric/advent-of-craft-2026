from datetime import date

import pytest
from pytest_bdd import given, parsers, scenarios, then, when

from elf_payroll.elf import Elf
from elf_payroll.night_shift_payrun import NightShiftPayrun
from elf_payroll.overtime_payrun import OvertimePayrun
from elf_payroll.payout import Paid, Refused
from elf_payroll.peak_season_payrun import PeakSeasonPayrun
from elf_payroll.standard_payrun import StandardPayrun
from elf_payroll.week import Week

CHRISTMAS_WEEK = Week(date(2026, 12, 21))
ORDINARY_WEEK = Week(date(2026, 12, 7))
RUNS = {
    "standard": StandardPayrun(),
    "night shift": NightShiftPayrun(),
    "peak season": PeakSeasonPayrun(),
    "overtime": OvertimePayrun(),
}
RUN = "(?P<run>standard|night shift|peak season|overtime)"

scenarios("christmas-week.feature")


@pytest.fixture
def payroll():
    return {"rest_hours": 12, "on_call": False}


@given(parsers.parse("a day elf paid {rate:g} an hour who logged {logged_hours:g} hours"))
def a_day_elf(payroll, rate, logged_hours):
    payroll.update(rate=rate, logged_hours=logged_hours, works_nights=False)


@given(parsers.parse("a night elf paid {rate:g} an hour who logged {logged_hours:g} hours"))
def a_night_elf(payroll, rate, logged_hours):
    payroll.update(rate=rate, logged_hours=logged_hours, works_nights=True)


@given("the elf is on call")
def the_elf_is_on_call(payroll):
    payroll["on_call"] = True


@given(parsers.parse("the elf had {rest_hours:g} hours of rest"))
def the_elf_had_hours_of_rest(payroll, rest_hours):
    payroll["rest_hours"] = rest_hours


@when(parsers.re(f"the {RUN} run pays the elf for Christmas week"))
def the_run_pays_for_christmas_week(payroll, run):
    pay_for(payroll, run, CHRISTMAS_WEEK)


@when(parsers.re(f"the {RUN} run pays the elf for an ordinary week"))
def the_run_pays_for_an_ordinary_week(payroll, run):
    pay_for(payroll, run, ORDINARY_WEEK)


@then(parsers.parse("the elf is paid {amount:g}"))
def the_elf_is_paid(payroll, amount):
    should_be_paid(payroll, amount)


@then(parsers.parse("the elf is paid {amount:g} on call"))
def the_elf_is_paid_on_call(payroll, amount):
    assert should_be_paid(payroll, amount).kind == "ON-CALL"


@then("the run refuses the elf for lack of night rest")
def the_run_refuses_for_lack_of_night_rest(payroll):
    assert payroll["payout"] == Refused("Not enough night rest for e99")


@then("the elf is refused under Article 1")
def the_elf_is_refused_under_article_1(payroll):
    assert payroll["payout"] == Refused("Not enough rest for e99")


def pay_for(payroll, run, week):
    elf = Elf(
        "e99",
        "Sprig",
        payroll["rate"],
        payroll["logged_hours"],
        payroll["rest_hours"],
        payroll["works_nights"],
        payroll["on_call"],
    )
    payroll["payout"] = RUNS[run].payout_for(elf, week)


def should_be_paid(payroll, amount):
    payout = payroll["payout"]
    assert isinstance(payout, Paid), payout
    assert payout.pay.amount == pytest.approx(amount)
    return payout.pay
