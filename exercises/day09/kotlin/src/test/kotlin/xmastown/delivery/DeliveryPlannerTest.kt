package xmastown.delivery

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DeliveryPlannerTest {

    private val ledger = DeliveryLedger(LocalDate.of(2026, 12, 24))
    private val planner = DeliveryPlanner(ledger)

    @Test
    fun `sends a digital gift by email`() {
        planner.chooseDeliveryMethod(Gift("G001", "E-book", 0, true), Destination("Paris", 2400, false, false))

        assertTrue(ledger.lines().contains("2026-12-24;G001;EML"))
    }

    @Test
    fun `sends a light gift to a near city by classic sleigh`() {
        planner.chooseDeliveryMethod(Gift("G002", "Teddy bear", 600, false), Destination("Rovaniemi", 120, false, false))

        assertTrue(ledger.lines().contains("2026-12-24;G002;SLG"))
    }

    @Test
    fun `sends a gift across the ocean by magic sleigh`() {
        planner.chooseDeliveryMethod(Gift("G003", "Kite", 900, false), Destination("Montréal", 4200, false, true))

        assertNotNull(ledger.findLastCode("G003"))
        assertTrue(ledger.lines().contains("2026-12-24;G003;SLG_MAGIC"))
    }
}
