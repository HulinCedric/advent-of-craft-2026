import pytest

from town.archive.legacy_log_format import LegacyLogFormat
from town.archive.report import Report
from town.registry.station_registry import StationRegistry

format = LegacyLogFormat(StationRegistry.load(), 19)


def test_a_notebook_page_becomes_a_report():
    page = ["13/12/98 03:06:33 IN Fig", "13/12/98 03:06:38 RE-T", "13/12/98 03:07:13 SIG RE"]
    assert format.convert(page, "RESERVOIR", "03:08:00") == (
        "1998-12-13 | RESERVOIR | 03:06:33 SHIFT Fig, 03:06:38 TRIP RESERVOIR, 03:07:13 ACK RESERVOIR | 03:08:00")


def test_a_converted_page_can_be_replayed():
    page = ["04/12/99 00:10:31 IN Plum", "04/12/99 00:10:41 SL-T"]
    assert Report.parse(format.convert(page, "SLEIGH", "00:11:00")).replay() == "RED@Plum"


def test_unknown_codes_are_refused():
    with pytest.raises(ValueError):
        format.convert(["04/12/99 00:10:41 XX-T"], "SLEIGH", "00:11:00")
