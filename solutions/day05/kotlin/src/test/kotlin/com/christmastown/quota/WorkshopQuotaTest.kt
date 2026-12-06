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
    fun workshopsUnderQuotaComeOutSortedByName() {
        val result = workshopsUnderQuota(listOf(adj("Train Shop", 10), adj("Doll Shop", 20), adj("Kite Shop", 30)))

        assertEquals(listOf("Doll Shop", "Kite Shop", "Train Shop"), result)
    }

    @Test
    fun adjustmentsOfTheSameWorkshopAreAddedUpReturnsIncluded() {
        val result = workshopsUnderQuota(listOf(adj("Train Shop", 30), adj("Kite Shop", 60), adj("Train Shop", 30), adj("Kite Shop", -25)))

        assertEquals(listOf("Kite Shop"), result)
    }
}
