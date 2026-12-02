"""The frost map of the Great Frost."""

from frost_map.frost_map import render


def map_of(*rows: str) -> str:
    return "\n".join(rows)


def test_counts_the_cracks_among_the_eight_neighbours_of_each_block():
    frost = [
        ".X..",
        "...X",
        "X...",
    ]

    assert render(frost) == map_of(
        "1X21",
        "222X",
        "X111",
    )


def test_a_frost_without_cracks_is_all_zeros():
    frost = [
        "...",
        "...",
    ]

    assert render(frost) == map_of(
        "000",
        "000",
    )


def test_a_single_block_of_frost_has_no_neighbours():
    assert render(["."]) == "0"


def test_the_edge_of_the_great_frost_is_not_straight_rows_can_have_different_lengths():
    frost = [
        ".X.",
        "X",
        "..",
    ]

    assert render(frost) == map_of(
        "2X1",
        "X",
        "11",
    )


def test_an_empty_survey_gives_an_empty_map():
    assert render([]) == ""
