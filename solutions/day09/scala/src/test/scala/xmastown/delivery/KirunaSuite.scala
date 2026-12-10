package xmastown.delivery

import xmastown.delivery.DestinationBuilder.aDestination

import java.time.LocalDate

class KirunaSuite extends munit.FunSuite:

  test("loads a sleigh for a parcel to Kiruna at exactly 500 km") {
    val ledger = DeliveryLedger(LocalDate.of(2026, 12, 24))
    val planner = DeliveryPlanner(ledger)

    planner.chooseDeliveryMethod(Gift("G042", "Wooden train", 1200, false), Destination("Kiruna", 500, false, false))

    assertEquals(ledger.lines, List("2026-12-24;G042;SLG", "2026-12-24;G042;TRK_MAGIC"))
  }

  test("Destination.isNear keeps the Workshop Map limit") {
    assert(!Destination("Kiruna", 500, false, false).isNear)
  }

  test("Kiruna is near for deliveries") {
    assert(aDestination.at(500).build.isNearForDeliveries)
  }
