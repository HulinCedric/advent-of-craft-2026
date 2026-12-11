package com.christmastown.quota

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import kotlin.test.Test

class WorkshopQuotaTest {

    private fun adj(workshop: String, units: Int) = Adjustment(workshop, units)

    @Test
    fun aWorkshopThatProducedLessThanFiftyUnitsIsUnderQuota() {
        workshopsUnderQuota(listOf(adj("Doll Shop", 30))) shouldContainExactly listOf("Doll Shop")
    }

    @Test
    fun aWorkshopThatProducedFiftyUnitsIsNotUnderQuota() {
        workshopsUnderQuota(listOf(adj("Doll Shop", 50))).shouldBeEmpty()
    }

    @Test
    fun `workshops under quota come out sorted by name`() {
        workshopsUnderQuota(
            listOf(
                adj("Train Shop", 10),
                adj("Doll Shop", 20),
                adj("Kite Shop", 30)
            )
        ).shouldContainExactly(
            "Doll Shop",
            "Kite Shop",
            "Train Shop"
        )
    }

    @Test
    fun `adjustments of the same workshop are added up, returns included`() {
        workshopsUnderQuota(
            listOf(
                adj("Train Shop", 30),
                adj("Kite Shop", 60),
                adj("Train Shop", 30),
                adj("Kite Shop", -25)
            )
        ).shouldContainExactly(
            "Kite Shop"
        )
    }
}
