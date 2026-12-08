package xmastown.delivery

import java.time.LocalDate
import scala.collection.mutable

class DeliveryLedger(night: LocalDate):

  private val entries = mutable.ListBuffer[String]()

  def record(gift: Gift, code: String): Unit =
    if code == null then
      return
    entries += night.toString + ";" + gift.getId + ";" + code

  def lines: List[String] = entries.toList

  def findLastCode(giftId: String): String =
    var last: String = null
    for line <- entries do
      val parts = line.split(";")
      if parts(1) == giftId then
        last = parts(2)
    last

  def countByCode: Map[String, Int] =
    val counts = mutable.TreeMap[String, Int]()
    for line <- entries do
      val code = line.split(";")(2)
      if counts.contains(code) then
        counts(code) = counts(code) + 1
      else
        counts(code) = 1
    scala.collection.immutable.TreeMap.from(counts)
