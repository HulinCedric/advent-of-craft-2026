package xmastown.greatfrost

/**
 * The frost map the Frost Golem reads every night, to know where the Great Frost needs refreezing.
 *
 * The survey comes in one row per line: 'X' is a crack, '.' is solid frost. On the map, a crack stays an 'X'
 * and every block of solid frost shows how many of its eight neighbours are cracked. Rows are separated by '\n'.
 */
private const val CRACK = 'X'

private val NEIGHBOURS = listOf(
    -1 to -1, -1 to 0, -1 to 1,
    0 to -1, 0 to 1,
    1 to -1, 1 to 0, 1 to 1,
)

fun render(frost: Array<CharArray>): String =
    frost.indices.joinToString("\n") { y -> renderRow(frost, y) }

private fun renderRow(frost: Array<CharArray>, y: Int): String =
    frost[y].indices.joinToString("") { x -> renderBlock(frost, y, x) }

private fun renderBlock(frost: Array<CharArray>, y: Int, x: Int): String {
    if (isCracked(frost, y, x)) {
        return CRACK.toString()
    }
    return cracksAround(frost, y, x).toString()
}

private fun cracksAround(frost: Array<CharArray>, y: Int, x: Int): Int =
    NEIGHBOURS.count { (dy, dx) -> isCracked(frost, y + dy, x + dx) }

private fun isCracked(frost: Array<CharArray>, y: Int, x: Int): Boolean =
    isOnTheMap(frost, y, x) && frost[y][x] == CRACK

private fun isOnTheMap(frost: Array<CharArray>, y: Int, x: Int): Boolean =
    y in frost.indices && x in frost[y].indices
