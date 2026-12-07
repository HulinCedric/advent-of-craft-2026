package leakalerts

import java.time.{Duration, Instant}
import scala.collection.mutable.ListBuffer

class LeakAlertsSuite extends munit.FunSuite:
  private val pip = Elf("Pip", 3)
  private val wren = Elf("Wren", 4)

  private def service(readings: Reading*)(pager: Pager = (_, _) => ()): LeakAlerts =
    LeakAlerts(() => readings.toList, pager)

  test("alerts the night elf when the level is low"):
    val alerts = service(Reading("north", 8))().alertsFor("north", List(pip))
    assertEquals(alerts.map(a => (a.elf, a.level)), List(("Pip", 8)))

  test("stays quiet when the level is fine"):
    assert(service(Reading("north", 20))().alertsFor("north", List(pip)).isEmpty)

  test("does not page the day shift"):
    assert(service(Reading("north", 8))().alertsFor("north", List(Elf("Tilly", 1))).isEmpty)

  test("ignores readings from other zones"):
    assert(service(Reading("south", 8))().alertsFor("north", List(Elf("Pip", 4))).isEmpty)

  test("every alert is paged"):
    val paged = ListBuffer.empty[Alert]
    val alerts = service(Reading("north", 5))((_, a) => paged += a).alertsFor("north", List(pip))
    assertEquals(paged.toList, alerts)

  test("counts elves on shifts three and four"):
    assertEquals(service()().nightCoverage(List(pip, wren, Elf("Tilly", 1))), 2)

  test("stamps the alert with the current time"):
    val alert = service(Reading("north", 5))().alertsFor("north", List(pip)).head
    assert(Duration.between(alert.at, Instant.now()).abs.compareTo(Duration.ofMillis(350)) <= 0)
