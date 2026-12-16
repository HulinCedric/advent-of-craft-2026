import pytest

from town.archive.report import Report


def pumps(events: str, time: str) -> str:
    return Report.parse(f"2026-12-01 | PUMPS | 03:00:00 SHIFT Ivy, {events} | {time}").replay()


def test_operator_sees_the_station_on_the_board():
    assert pumps("03:04:00 TRIP PUMPS", "03:05:00") == "RED@Ivy"


def test_morning_log_at_the_pump_house():
    assert pumps("03:01:00 WATCH PUMPS, 03:01:12 WATCH PUMPS", "03:02:00") == "YELLOW@Ivy"


def test_report_is_repeatable():
    entry = Report.parse("2003-11-18 | MILL | 03:01:11 SHIFT Kit, 03:04:00 TRIP MILL | 03:10:00")
    assert entry.replay() == "RED@Kit"
    assert entry.replay() == "RED@Kit"


def test_can_look_at_a_single_station():
    assert pumps("03:04:00 TRIP MILL", "03:05:00") == "DARK"


def test_events_after_the_snapshot_are_rejected():
    with pytest.raises(ValueError):
        pumps("03:04:00 TRIP MILL", "03:03:59")


def test_events_cannot_go_backwards():
    with pytest.raises(ValueError):
        pumps("03:04:00 TRIP MILL, 03:01:00 ACK MILL", "03:05:00")
