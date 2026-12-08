from sleigh_loading_bay.gift import Gift
from sleigh_loading_bay.sleigh_load import print_load

FIVE_REINDEER = 5


def test_lists_each_gift_then_reports_ok(capsys):
    print_load([Gift("train", 2.5), Gift("bike", 12.0)], FIVE_REINDEER)

    assert capsys.readouterr().out == "train 2.5kg\nbike 12.0kg\nOK 14.5\n"


def test_reports_overload_above_the_limit(capsys):
    print_load([Gift("piano", 300.0), Gift("anvil", 201.0)], FIVE_REINDEER)

    assert capsys.readouterr().out == "piano 300.0kg\nanvil 201.0kg\nOVERLOAD\n"


def test_exactly_the_limit_is_still_ok(capsys):
    print_load([Gift("piano", 500.0)], FIVE_REINDEER)

    assert capsys.readouterr().out == "piano 500.0kg\nOK 500.0\n"


def test_the_limit_grows_with_the_team(capsys):
    print_load([Gift("piano", 600.0)], 9)

    assert capsys.readouterr().out == "piano 600.0kg\nOK 600.0\n"


def test_a_small_team_overloads_sooner(capsys):
    print_load([Gift("piano", 400.0)], 3)

    assert capsys.readouterr().out == "piano 400.0kg\nOVERLOAD\n"
