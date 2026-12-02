package xmastown.greatfrost

/**
 * The frost map the Frost Golem reads every night, to know where the Great Frost needs refreezing.
 *
 * The survey comes in one row per line: 'X' is a crack, '.' is solid frost. On the map, a crack stays an 'X'
 * and every block of solid frost shows how many of its eight neighbours are cracked. Rows are separated by '\n'.
 */
fun render(frost: Array<CharArray>): String {
    val map = StringBuilder()
    for (y in frost.indices) {
        for (x in frost[y].indices) {
            if (frost[y][x] == 'X') {
                map.append('X')
            } else {
                var cracks = 0
                for (dy in -1..1) {
                    for (dx in -1..1) {
                        if (dy != 0 || dx != 0) {
                            val ny = y + dy
                            val nx = x + dx
                            if (ny >= 0 && ny < frost.size) {
                                if (nx >= 0 && nx < frost[ny].size) {
                                    if (frost[ny][nx] == 'X') {
                                        cracks++
                                    }
                                }
                            }
                        }
                    }
                }
                map.append(cracks)
            }
        }
        if (y < frost.size - 1) {
            map.append('\n')
        }
    }
    return map.toString()
}
