from datetime import datetime, timedelta, timezone
from unittest.mock import Mock

from leak_alerts import Elf, LeakAlerts, Reading


PIP = Elf("Pip", 3)


def service(*readings, pager=None):
    return LeakAlerts(lambda: list(readings), pager or Mock())


def test_alerts_the_night_elf_when_the_level_is_low():
    alerts = service(Reading("north", 8)).alerts_for("north", [PIP])
    assert [(a.elf, a.level) for a in alerts] == [("Pip", 8)]


def test_stays_quiet_when_the_level_is_fine():
    assert service(Reading("north", 20)).alerts_for("north", [PIP]) == []


def test_does_not_page_the_day_shift():
    assert service(Reading("north", 8)).alerts_for("north", [Elf("Tilly", 1)]) == []


def test_ignores_readings_from_other_zones():
    assert service(Reading("south", 8)).alerts_for("north", [Elf("Pip", 4)]) == []


def test_every_alert_is_paged():
    pager = Mock()
    alerts = service(Reading("north", 5), pager=pager).alerts_for("north", [PIP])
    assert [call.args[1] for call in pager.call_args_list] == alerts


def test_counts_elves_on_shifts_three_and_four():
    assert service().night_coverage([PIP, Elf("Wren", 4), Elf("Tilly", 1)]) == 2


def test_stamps_the_alert_with_the_current_time():
    alert, = service(Reading("north", 5)).alerts_for("north", [PIP])
    assert abs(datetime.now(timezone.utc) - alert.at) <= timedelta(milliseconds=350)
