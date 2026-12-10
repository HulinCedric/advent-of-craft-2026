package xmastown.delivery

import xmastown.delivery.DestinationBuilder.Companion.aDestination
import xmastown.delivery.GiftBuilder.Companion.aDigitalGift
import xmastown.delivery.GiftBuilder.Companion.aParcel
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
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
        val parcel = aParcel().weighing(1200).build()

        planner.chooseDeliveryMethod(parcel, aDestination().at(120).build())

        assertEquals(ledgerLinesOf(parcel, "SLG", "TRK_MAGIC"), ledger.lines())
    }

    @Test
    fun `sends a gift across the ocean by magic sleigh`() {
        planner.chooseDeliveryMethod(Gift("G003", "Kite", 900, false), Destination("Montréal", 4200, false, true))

        assertNotNull(ledger.findLastCode("G003"))
        assertTrue(ledger.lines().contains("2026-12-24;G003;SLG_MAGIC"))
    }

    @Test
    fun `flies a parcel under 1 kg to a near city by drone`() {
        val parcel = aParcel().weighing(600).build()

        planner.chooseDeliveryMethod(parcel, aDestination().at(120).build())

        assertEquals(ledgerLinesOf(parcel, "DRN", "TRK_MAGIC"), ledger.lines())
    }

    @Test
    fun `flies a parcel of 999 g to Kiruna at exactly 500 km`() {
        val parcel = aParcel().weighing(999).build()

        planner.chooseDeliveryMethod(parcel, aDestination().at(500).build())

        assertEquals(ledgerLinesOf(parcel, "DRN", "TRK_MAGIC"), ledger.lines())
    }

    @Test
    fun `flies a parcel of 0 g by drone`() {
        val parcel = aParcel().weighing(0).build()

        planner.chooseDeliveryMethod(parcel, aDestination().at(120).build())

        assertEquals(ledgerLinesOf(parcel, "DRN", "TRK_MAGIC"), ledger.lines())
    }

    @Test
    fun `keeps the classic sleigh for a parcel of exactly 1 kg`() {
        val parcel = aParcel().weighing(1000).build()

        planner.chooseDeliveryMethod(parcel, aDestination().at(120).build())

        assertEquals(ledgerLinesOf(parcel, "SLG", "TRK_MAGIC"), ledger.lines())
    }

    @Test
    fun `does not fly a digital gift`() {
        val gift = aDigitalGift().weighing(600).build()

        planner.chooseDeliveryMethod(gift, aDestination().at(120).build())

        assertEquals(ledgerLinesOf(gift, "EML", "SLG", "TRK_MAGIC"), ledger.lines())
    }

    @Test
    fun `does not fly a parcel to a destination that is not near`() {
        val parcel = aParcel().weighing(600).build()

        planner.chooseDeliveryMethod(parcel, aDestination().at(501).build())

        assertEquals(ledgerLinesOf(parcel, "TRK_MAGIC"), ledger.lines())
    }

    @Test
    fun `flies a parcel across the sea and adds the magic sleigh`() {
        val parcel = aParcel().weighing(600).build()

        planner.chooseDeliveryMethod(parcel, aDestination().at(400).acrossTheSea().build())

        assertEquals(ledgerLinesOf(parcel, "DRN", "SLG_MAGIC", "TRK_MAGIC"), ledger.lines())
    }

    private fun ledgerLinesOf(gift: Gift, vararg codes: String) = codes.map { "2026-12-24;${gift.id};$it" }
}
