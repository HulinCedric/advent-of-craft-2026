package christmastown.payroll

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path}
import java.util.Locale
import scala.util.control.NonFatal

import christmastown.payroll.Roster.*

class PayrollGoldenMasterSuite extends munit.FunSuite:

  private val Approved = Path.of("src/test/resources/payroll.approved.txt")
  private val Received = Path.of("src/test/resources/payroll.received.txt")

  test("payruns keep paying the same way") {
    val out =
      section("standard", StandardPayrun(), DayElves) +
        section("night shift", NightShiftPayrun(), NightElves) +
        section("peak season", PeakSeasonPayrun(), DayElves) +
        section("overtime", OvertimePayrun(), HeavyTimesheets)
    verify(out)
  }

  private def section(title: String, payrun: Payrun, elves: List[Elf]): String =
    s"# $title\n" + elves.map(elf => s"${elf.id} ${render(payrun, elf)}\n").mkString

  private def render(payrun: Payrun, elf: Elf): String =
    try
      val pay = payrun.pay(elf, PeakWeek)
      "%s %.2f".formatLocal(Locale.ROOT, pay.kind, pay.amount)
    catch case NonFatal(refused) => s"REFUSED ${refused.getMessage}"

  private def verify(actual: String): Unit =
    if !Files.exists(Approved) then
      Files.writeString(Received, actual, StandardCharsets.UTF_8)
      fail(s"No approved file yet. Review $Received and rename it to $Approved")
    val approved = Files.readString(Approved, StandardCharsets.UTF_8).replace("\r\n", "\n")
    if approved != actual then Files.writeString(Received, actual, StandardCharsets.UTF_8)
    else Files.deleteIfExists(Received)
    assertEquals(actual, approved)
