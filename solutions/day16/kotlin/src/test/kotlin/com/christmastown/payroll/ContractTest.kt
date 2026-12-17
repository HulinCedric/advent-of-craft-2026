package com.christmastown.payroll

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ContractTest {

    @Test
    fun everyRunRefusesAnElfWithoutAValidContract() {
        val noContract = Elf("e11", "Cocoa", 0.0, 38.0, 14.0, worksNights = false, onCall = false)

        for (payrun in listOf(StandardPayrun(), NightShiftPayrun(), PeakSeasonPayrun(), OvertimePayrun())) {
            assertEquals(Payout.Refused("No valid contract for e11"), payrun.payoutFor(noContract, ANY_WEEK))
        }
    }

    private companion object {
        val ANY_WEEK = Week(LocalDate.of(2026, 12, 7))
    }
}
