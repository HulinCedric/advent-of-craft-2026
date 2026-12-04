package com.christmastown.quota

import kotlin.test.Test
import kotlin.test.assertEquals

class WorkshopQuotaTest {

    private fun adj(workshop: String, units: Int) = Adjustment(workshop, units)

    @Test
    fun aWorkshopThatProducedLessThanFiftyUnitsIsUnderQuota() {
        assertEquals(listOf("Doll Shop"), workshopsUnderQuota(listOf(adj("Doll Shop", 30))))
    }

    @Test
    fun aWorkshopThatProducedFiftyUnitsIsNotUnderQuota() {
        assertEquals(emptyList(), workshopsUnderQuota(listOf(adj("Doll Shop", 50))))
    }

    @Test
    fun `workshops under quota come out sorted by name`() {
        assertEquals(
            expected = listOf(
                "Doll Shop",
                "Kite Shop",
                "Train Shop"
            ),
            actual = workshopsUnderQuota(
                listOf(
                    adj("Train Shop", 10),
                    adj("Doll Shop", 20),
                    adj("Kite Shop", 30)
                )
            )
        )

    }

    // TODO: scenario - adjustments of the same workshop are added up, returns (negative units) included: Train Shop 30, Kite Shop 60, Train Shop 30, Kite Shop -25 -> Kite Shop
}
