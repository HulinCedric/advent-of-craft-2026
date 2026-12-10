package xmastown.delivery

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Path}
import java.time.LocalDate

class DeliveryNightSuite extends munit.FunSuite:

  private val Folder = Path.of("src/test/scala/xmastown/delivery")
  private val Approved = Folder.resolve("DeliveryNightSuite.approved.txt")
  private val Received = Folder.resolve("DeliveryNightSuite.received.txt")

  private val Weights = List(0, 600, 999, 1000, 1200, 30000, 30001)
  private val Distances = List(120, 499, 500, 501, 4200)
  private val Waters = List((false, false), (true, false), (false, true), (true, true))

  test("pins the deliveries of the night") {
    val ledger = DeliveryLedger(LocalDate.of(2026, 12, 24))
    val planner = DeliveryPlanner(ledger)
    val report = StringBuilder()
    var number = 0

    for
      digital <- List(false, true)
      weight <- Weights
      destination <- destinations
    do
      number += 1
      val gift = Gift(f"G$number%03d", "Gift", weight, digital)
      val before = ledger.lines.size
      planner.chooseDeliveryMethod(gift, destination.orNull)
      val codes = ledger.lines.drop(before).map(_.split(";")(2)).mkString(",")
      report.append(s"${gift.id} digital=${capitalized(digital)} weight=$weight -> ${describe(destination)} : $codes\n")
    report.append(ledger.countByCode.map((code, count) => s"$code=$count").mkString(", ")).append('\n')

    verify(report.toString)
  }

  private def destinations: List[Option[Destination]] =
    None :: (for distance <- Distances; (sea, ocean) <- Waters yield Some(Destination("City", distance, sea, ocean)))

  private def describe(destination: Option[Destination]): String =
    destination.fold("nowhere")(d => s"${d.distanceKm}km sea=${capitalized(d.crossesSea)} ocean=${capitalized(d.crossesOcean)}")

  private def capitalized(value: Boolean): String = if value then "True" else "False"

  private def verify(received: String): Unit =
    val approved = if Files.exists(Approved) then Files.readString(Approved, UTF_8) else ""
    if approved != received then
      Files.writeString(Received, received, UTF_8)
      fail(s"The night changed: compare $Received with $Approved")
    Files.deleteIfExists(Received)
