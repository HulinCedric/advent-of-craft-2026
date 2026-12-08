package xmastown.delivery

import java.time.LocalDate

@main def deliveryNight(): Unit =
  val ledger = DeliveryLedger(LocalDate.of(2026, 12, 24))
  val planner = DeliveryPlanner(ledger)
  planner.verbose = true

  planner.chooseDeliveryMethod(Gift("G001", "Wooden train", 1200, false), Destination("Rovaniemi", 120, false, false))
  planner.chooseDeliveryMethod(Gift("G002", "Snow globe", 800, false), Destination("Montréal", 4200, false, true))
  planner.chooseDeliveryMethod(Gift("G003", "Video game", 0, true), null)
  planner.chooseDeliveryMethod(Gift("G004", "Rocking horse", 32000, false), Destination("Tromsø", 380, false, false))

  ledger.lines.foreach(println)
  println(ledger.countByCode.map((code, count) => code + "=" + count).mkString(", "))
