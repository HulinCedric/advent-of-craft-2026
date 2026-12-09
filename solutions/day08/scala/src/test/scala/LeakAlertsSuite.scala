package leakalerts

import java.time.{Clock, Instant, ZoneOffset}
import scala.collection.mutable.ListBuffer

class LeakAlertsSuite extends munit.FunSuite:
  private val pip = Elf("Pip", 3)
  private val wren = Elf("Wren", 4)
  private val now = Instant.parse("2026-12-01T03:00:00Z")
  private val clock = Clock.fixed(now, ZoneOffset.UTC)

  private def service(readings: Reading*)(pager: Pager = (_, _) => ()): LeakAlerts =
    LeakAlerts(() => readings.toList, pager, "test-key", clock)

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

  test("pages once with the lowest level"):
    val paged = ListBuffer.empty[Alert]
    service(Reading("north", 9), Reading("north", 4))((_, a) => paged += a).alertsFor("north", List(pip))
    assertEquals(paged.toList.map(_.level), List(4))

  test("reads sensors once for the whole shift"):
    var reads = 0
    val store: ReadingStore = () =>
      reads += 1
      List(Reading("north", 5))
    LeakAlerts(store, (_, _) => (), "test-key", clock).alertsFor("north", List(pip, wren, Elf("Bo", 3)))
    assertEquals(reads, 1)

  test("stamps the alert with clock time even if the pager is slow"):
    val alerts = service(Reading("north", 5))((_, _) => Thread.sleep(200)).alertsFor("north", List(pip))
    assertEquals(alerts.head.at, now)

  test("keeps paging after a failure"):
    val paged = ListBuffer.empty[Alert]
    val pager: Pager = (_, alert) =>
      if alert.elf == "Pip" then throw IllegalStateException("pager offline")
      paged += alert
    val reported = service(Reading("north", 5))(pager).alertsFor("north", List(pip, wren))
    assertEquals(paged.toList.map(_.elf), List("Wren"))
    assertEquals(reported, paged.toList)

  test("leaves a gap between pages"):
    val times = ListBuffer.empty[Long]
    service(Reading("north", 5))((_, _) => times += System.nanoTime()).alertsFor("north", List(pip, wren))
    assert(times(1) - times.head >= 190_000_000L)
