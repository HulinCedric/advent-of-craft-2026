package com.christmastown.payroll

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class PayTest {

    @Test
    fun aPayIsRoundedHalfUpToTheCent() {
        assertEquals(0.13, Pay("e11", ANY_WEEK, 0.125, "REG").amount)
        assertEquals(0.12, Pay("e11", ANY_WEEK, 0.124, "REG").amount)
        assertEquals(456.0, Pay("e11", ANY_WEEK, 456.0, "REG").amount)
    }

    private companion object {
        val ANY_WEEK = Week(LocalDate.of(2026, 12, 7))
    }
}
