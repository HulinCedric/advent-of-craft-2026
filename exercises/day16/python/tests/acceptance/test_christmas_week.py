from datetime import date

import pytest
from pytest_bdd import given, parsers, scenarios, then, when

from elf_payroll.elf import Elf
from elf_payroll.standard_payrun import StandardPayrun
from elf_payroll.week import Week

CHRISTMAS_WEEK = Week(date(2026, 12, 21))

scenarios("christmas-week.feature")


@pytest.fixture
def payroll():
    return {"on_call": False}


@given(parsers.parse("a day elf paid {rate:g} an hour who logged {logged_hours:g} hours"))
def a_day_elf(payroll, rate, logged_hours):
    payroll.update(rate=rate, logged_hours=logged_hours)


@given("the elf is on call")
def the_elf_is_on_call(payroll):
    payroll["on_call"] = True


@when("the standard run pays the elf for Christmas week")
def the_standard_run_pays_for_christmas_week(payroll):
    elf = Elf("e99", "Sprig", payroll["rate"], payroll["logged_hours"], 12, False, payroll["on_call"])
    payroll["pay"] = StandardPayrun().pay(elf, CHRISTMAS_WEEK)


@then(parsers.parse("the elf is paid {amount:g} on call"))
def the_elf_is_paid_on_call(payroll, amount):
    pay = payroll["pay"]
    assert pay.amount == pytest.approx(amount)
    assert pay.kind == "ON-CALL"
