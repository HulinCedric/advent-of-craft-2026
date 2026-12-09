package leakalerts

import java.time.{Clock, Instant}
import scala.collection.mutable.ListBuffer
import scala.util.control.NonFatal

case class Elf(name: String, shift: Int):
  def isOnNightShift: Boolean = shift == 3 || shift == 4
case class Reading(zone: String, level: Int)
case class Alert(elf: String, level: Int, at: Instant)
type ReadingStore = () => List[Reading]
type Pager = (String, Alert) => Unit

class LeakAlerts(readings: ReadingStore, pager: Pager, key: String, clock: Clock):
  private val lowWaterLevel = 12
  private val pagerGapMillis = 200

  def alertsFor(zone: String, elves: List[Elf]): List[Alert] =
    readings()
      .filter(r => r.zone == zone && r.level < lowWaterLevel)
      .minByOption(_.level)
      .fold(List.empty[Alert])(lowest => pageTheNightShift(elves, lowest.level))

  private def pageTheNightShift(elves: List[Elf], level: Int): List[Alert] =
    val paged = ListBuffer.empty[Alert]
    for elf <- elves if elf.isOnNightShift do
      val alert = Alert(elf.name, level, clock.instant())
      try
        pager(key, alert)
        paged += alert
      catch case NonFatal(_) => ()
      try Thread.sleep(pagerGapMillis)
      catch case _: InterruptedException => Thread.currentThread().interrupt()
    paged.toList

  def nightCoverage(elves: List[Elf]): Int = elves.count(_.isOnNightShift)
