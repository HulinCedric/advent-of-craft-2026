package xmastown.delivery

import xmastown.delivery.DestinationBuilder.Companion.aDestination
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KirunaTest {

    @Test
    fun `loads a sleigh for a parcel to Kiruna at exactly 500 km`() {
        val ledger = DeliveryLedger(LocalDate.of(2026, 12, 24))
        val planner = DeliveryPlanner(ledger)

        planner.chooseDeliveryMethod(Gift("G042", "Wooden train", 1200, false), Destination("Kiruna", 500, false, false))

        assertEquals(listOf("2026-12-24;G042;SLG", "2026-12-24;G042;TRK_MAGIC"), ledger.lines())
    }

    @Test
    fun `Destination isNear keeps the Workshop Map limit`() {
        assertFalse(Destination("Kiruna", 500, false, false).isNear())
    }

    @Test
    fun `Kiruna is near for deliveries`() {
        assertTrue(aDestination().at(500).build().isNearForDeliveries)
    }
}
