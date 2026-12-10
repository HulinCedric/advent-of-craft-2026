package xmastown.delivery

import xmastown.delivery.DestinationBuilder.aDestination
import xmastown.delivery.GiftBuilder.{aDigitalGift, aParcel}

import java.time.LocalDate

class DeliveryPlannerSuite extends munit.FunSuite:

  private var ledger: DeliveryLedger = null
  private var planner: DeliveryPlanner = null

  override def beforeEach(context: BeforeEach): Unit =
    ledger = DeliveryLedger(LocalDate.of(2026, 12, 24))
    planner = DeliveryPlanner(ledger)

  private def ledgerLinesOf(gift: Gift, codes: String*): List[String] =
    codes.map(code => s"2026-12-24;${gift.id};$code").toList

  test("sends a digital gift by email") {
    planner.chooseDeliveryMethod(Gift("G001", "E-book", 0, true), Destination("Paris", 2400, false, false))

    assert(ledger.lines.contains("2026-12-24;G001;EML"))
  }

  test("sends a light gift to a near city by classic sleigh") {
    val parcel = aParcel.weighing(1200).build

    planner.chooseDeliveryMethod(parcel, aDestination.at(120).build)

    assertEquals(ledger.lines, ledgerLinesOf(parcel, "SLG", "TRK_MAGIC"))
  }

  test("sends a gift across the ocean by magic sleigh") {
    planner.chooseDeliveryMethod(Gift("G003", "Kite", 900, false), Destination("Montréal", 4200, false, true))

    assert(ledger.findLastCode("G003") != null)
    assert(ledger.lines.contains("2026-12-24;G003;SLG_MAGIC"))
  }

  test("flies a parcel under 1 kg to a near city by drone") {
    val parcel = aParcel.weighing(600).build

    planner.chooseDeliveryMethod(parcel, aDestination.at(120).build)

    assertEquals(ledger.lines, ledgerLinesOf(parcel, "DRN", "TRK_MAGIC"))
  }

  test("flies a parcel of 999 g to Kiruna at exactly 500 km") {
    val parcel = aParcel.weighing(999).build

    planner.chooseDeliveryMethod(parcel, aDestination.at(500).build)

    assertEquals(ledger.lines, ledgerLinesOf(parcel, "DRN", "TRK_MAGIC"))
  }

  test("flies a parcel of 0 g by drone") {
    val parcel = aParcel.weighing(0).build

    planner.chooseDeliveryMethod(parcel, aDestination.at(120).build)

    assertEquals(ledger.lines, ledgerLinesOf(parcel, "DRN", "TRK_MAGIC"))
  }

  test("keeps the classic sleigh for a parcel of exactly 1 kg") {
    val parcel = aParcel.weighing(1000).build

    planner.chooseDeliveryMethod(parcel, aDestination.at(120).build)

    assertEquals(ledger.lines, ledgerLinesOf(parcel, "SLG", "TRK_MAGIC"))
  }

  test("does not fly a digital gift") {
    val gift = aDigitalGift.weighing(600).build

    planner.chooseDeliveryMethod(gift, aDestination.at(120).build)

    assertEquals(ledger.lines, ledgerLinesOf(gift, "EML", "SLG", "TRK_MAGIC"))
  }

  test("does not fly a parcel to a destination that is not near") {
    val parcel = aParcel.weighing(600).build

    planner.chooseDeliveryMethod(parcel, aDestination.at(501).build)

    assertEquals(ledger.lines, ledgerLinesOf(parcel, "TRK_MAGIC"))
  }

  test("flies a parcel across the sea and adds the magic sleigh") {
    val parcel = aParcel.weighing(600).build

    planner.chooseDeliveryMethod(parcel, aDestination.at(400).acrossTheSea.build)

    assertEquals(ledger.lines, ledgerLinesOf(parcel, "DRN", "SLG_MAGIC", "TRK_MAGIC"))
  }
