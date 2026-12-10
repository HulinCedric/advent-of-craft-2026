package com.christmastown.payroll

import com.christmastown.payroll.Roster.DAY_ELVES
import com.christmastown.payroll.Roster.HEAVY_TIMESHEETS
import com.christmastown.payroll.Roster.NIGHT_ELVES
import com.christmastown.payroll.Roster.PEAK_WEEK
import java.nio.file.Files
import java.nio.file.Path
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.fail

class PayrollGoldenMasterTest {

    @Test
    fun payrunsKeepPayingTheSameWay() {
        val out = StringBuilder()
        section(out, "standard", StandardPayrun(), DAY_ELVES)
        section(out, "night shift", NightShiftPayrun(), NIGHT_ELVES)
        section(out, "peak season", PeakSeasonPayrun(), DAY_ELVES)
        section(out, "overtime", OvertimePayrun(), HEAVY_TIMESHEETS)
        verify(out.toString())
    }

    private fun section(out: StringBuilder, title: String, payrun: Payrun, elves: List<Elf>) {
        out.append("# ").append(title).append('\n')
        for (elf in elves) {
            out.append(elf.id).append(' ').append(render(payrun, elf)).append('\n')
        }
    }

    private fun render(payrun: Payrun, elf: Elf): String =
        try {
            val pay = payrun.pay(elf, PEAK_WEEK)
            "%s %.2f".format(Locale.ROOT, pay.kind, pay.amount)
        } catch (refused: RuntimeException) {
            "REFUSED ${refused.message}"
        }

    private fun verify(actual: String) {
        if (!Files.exists(APPROVED)) {
            Files.writeString(RECEIVED, actual)
            fail("No approved file yet. Review $RECEIVED and rename it to $APPROVED")
        }
        val approved = Files.readString(APPROVED).replace("\r\n", "\n")
        if (approved != actual) {
            Files.writeString(RECEIVED, actual)
        } else {
            Files.deleteIfExists(RECEIVED)
        }
        assertEquals(approved, actual)
    }

    private companion object {
        val APPROVED: Path = Path.of("src/test/resources/payroll.approved.txt")
        val RECEIVED: Path = Path.of("src/test/resources/payroll.received.txt")
    }
}
