package town

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import town.archive.LegacyLogFormat
import town.archive.Report
import town.registry.StationRegistry

class LegacyLogFormatTest {
    private val format = LegacyLogFormat(StationRegistry.load(), 19)

    @Test
    fun `a notebook page becomes a report`() {
        val page = listOf("13/12/98 03:06:33 IN Fig", "13/12/98 03:06:38 RE-T", "13/12/98 03:07:13 SIG RE")
        assertEquals(
            "1998-12-13 | RESERVOIR | 03:06:33 SHIFT Fig, 03:06:38 TRIP RESERVOIR, 03:07:13 ACK RESERVOIR | 03:08:00",
            format.convert(page, "RESERVOIR", "03:08:00"),
        )
    }

    @Test
    fun `a converted page can be replayed`() {
        val page = listOf("04/12/99 00:10:31 IN Plum", "04/12/99 00:10:41 SL-T")
        assertEquals("RED@Plum", Report.parse(format.convert(page, "SLEIGH", "00:11:00")).replay())
    }

    @Test
    fun `unknown codes are refused`() {
        assertFailsWith<IllegalArgumentException> {
            format.convert(listOf("04/12/99 00:10:41 XX-T"), "SLEIGH", "00:11:00")
        }
    }
}
