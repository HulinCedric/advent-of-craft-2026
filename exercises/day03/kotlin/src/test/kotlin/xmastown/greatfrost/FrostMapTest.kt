package xmastown.greatfrost

import kotlin.test.Test
import kotlin.test.assertEquals

// The frost map of the Great Frost
class FrostMapTest {

    private fun frost(vararg rows: String): Array<CharArray> = rows.map { it.toCharArray() }.toTypedArray()

    private fun map(vararg rows: String): String = rows.joinToString("\n")

    @Test
    fun `counts the cracks among the eight neighbours of each block`() {
        val frost = frost(
            ".X..",
            "...X",
            "X...",
        )

        assertEquals(map(
            "1X21",
            "222X",
            "X111",
        ), render(frost))
    }

    @Test
    fun `a frost without cracks is all zeros`() {
        val frost = frost(
            "...",
            "...",
        )

        assertEquals(map(
            "000",
            "000",
        ), render(frost))
    }

    @Test
    fun `a single block of frost has no neighbours`() {
        assertEquals("0", render(frost(".")))
    }

    @Test
    fun `the edge of the Great Frost is not straight - rows can have different lengths`() {
        val frost = frost(
            ".X.",
            "X",
            "..",
        )

        assertEquals(map(
            "2X1",
            "X",
            "11",
        ), render(frost))
    }

    @Test
    fun `an empty survey gives an empty map`() {
        assertEquals("", render(frost()))
    }
}
