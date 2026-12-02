"""The frost map the Frost Golem reads every night, to know where the Great Frost needs refreezing.

The survey comes in one row per string: 'X' is a crack, '.' is solid frost. On the map, a crack stays an 'X'
and every block of solid frost shows how many of its eight neighbours are cracked. Rows are separated by '\n'.
"""


def render(frost: list[str]) -> str:
    frost_map = ""
    for y in range(len(frost)):
        for x in range(len(frost[y])):
            if frost[y][x] == "X":
                frost_map += "X"
            else:
                cracks = 0
                for dy in range(-1, 2):
                    for dx in range(-1, 2):
                        if dy != 0 or dx != 0:
                            ny = y + dy
                            nx = x + dx
                            if ny >= 0 and ny < len(frost):
                                if nx >= 0 and nx < len(frost[ny]):
                                    if frost[ny][nx] == "X":
                                        cracks += 1
                frost_map += str(cracks)
        if y < len(frost) - 1:
            frost_map += "\n"
    return frost_map
