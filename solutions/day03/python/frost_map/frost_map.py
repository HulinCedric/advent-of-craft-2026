"""The frost map the Frost Golem reads every night, to know where the Great Frost needs refreezing.

The survey comes in one row per string: 'X' is a crack, '.' is solid frost. On the map, a crack stays an 'X'
and every block of solid frost shows how many of its eight neighbours are cracked. Rows are separated by '\n'.
"""

CRACK = "X"

NEIGHBOURS = [
    (-1, -1), (-1, 0), (-1, 1),
    (0, -1), (0, 1),
    (1, -1), (1, 0), (1, 1),
]


def render(frost: list[str]) -> str:
    return "\n".join(_render_row(frost, y) for y in range(len(frost)))


def _render_row(frost: list[str], y: int) -> str:
    return "".join(_render_block(frost, y, x) for x in range(len(frost[y])))


def _render_block(frost: list[str], y: int, x: int) -> str:
    if _is_cracked(frost, y, x):
        return CRACK
    return str(_cracks_around(frost, y, x))


def _cracks_around(frost: list[str], y: int, x: int) -> int:
    return sum(_is_cracked(frost, y + dy, x + dx) for dy, dx in NEIGHBOURS)


def _is_cracked(frost: list[str], y: int, x: int) -> bool:
    return _is_on_the_map(frost, y, x) and frost[y][x] == CRACK


def _is_on_the_map(frost: list[str], y: int, x: int) -> bool:
    return 0 <= y < len(frost) and 0 <= x < len(frost[y])
