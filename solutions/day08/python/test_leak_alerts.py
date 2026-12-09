from datetime import datetime, timezone
from time import perf_counter, sleep
from unittest.mock import Mock

from leak_alerts import Elf, LeakAlerts, Reading


PIP = Elf("Pip", 3)
WREN = Elf("Wren", 4)
NOW = datetime(2026, 12, 1, 3, tzinfo=timezone.utc)


def service(*readings, pager=None):
    return LeakAlerts(lambda: list(readings), pager or Mock(), "test-key", lambda: NOW)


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


def test_pages_once_with_the_lowest_level():
    pager = Mock()
    service(Reading("north", 9), Reading("north", 4), pager=pager).alerts_for("north", [PIP])
    assert [call.args[1].level for call in pager.call_args_list] == [4]


def test_reads_sensors_once_for_the_whole_shift():
    readings = Mock(return_value=[Reading("north", 5)])
    LeakAlerts(readings, Mock(), "test-key", lambda: NOW).alerts_for("north", [PIP, WREN, Elf("Bo", 3)])
    readings.assert_called_once_with()


def test_stamps_the_alert_with_clock_time_even_if_the_pager_is_slow():
    slow_pager = lambda key, alert: sleep(0.2)
    alert, = service(Reading("north", 5), pager=slow_pager).alerts_for("north", [PIP])
    assert alert.at == NOW


def test_keeps_paging_after_a_failure():
    paged = []

    def pager(key, alert):
        if alert.elf == "Pip":
            raise OSError("pager offline")
        paged.append(alert)

    reported = service(Reading("north", 5), pager=pager).alerts_for("north", [PIP, WREN])
    assert [alert.elf for alert in paged] == ["Wren"]
    assert reported == paged


def test_leaves_a_gap_between_pages():
    times = []
    service(Reading("north", 5), pager=lambda key, alert: times.append(perf_counter())).alerts_for("north", [PIP, WREN])
    assert times[1] - times[0] >= 0.19
