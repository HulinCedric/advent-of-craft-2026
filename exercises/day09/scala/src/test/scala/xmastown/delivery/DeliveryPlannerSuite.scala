package xmastown.delivery

import java.time.LocalDate

class DeliveryPlannerSuite extends munit.FunSuite:

  private var ledger: DeliveryLedger = null
  private var planner: DeliveryPlanner = null

  override def beforeEach(context: BeforeEach): Unit =
    ledger = DeliveryLedger(LocalDate.of(2026, 12, 24))
    planner = DeliveryPlanner(ledger)

  test("sends a digital gift by email") {
    planner.chooseDeliveryMethod(Gift("G001", "E-book", 0, true), Destination("Paris", 2400, false, false))

    assert(ledger.lines.contains("2026-12-24;G001;EML"))
  }

  test("sends a light gift to a near city by classic sleigh") {
    planner.chooseDeliveryMethod(Gift("G002", "Teddy bear", 600, false), Destination("Rovaniemi", 120, false, false))

    assert(ledger.lines.contains("2026-12-24;G002;SLG"))
  }

  test("sends a gift across the ocean by magic sleigh") {
    planner.chooseDeliveryMethod(Gift("G003", "Kite", 900, false), Destination("Montréal", 4200, false, true))

    assert(ledger.findLastCode("G003") != null)
    assert(ledger.lines.contains("2026-12-24;G003;SLG_MAGIC"))
  }
