package christmastown.payroll

import java.time.LocalDate

object Roster:

  val PeakWeek: Week = Week(LocalDate.of(2026, 12, 7))

  // Day shift
  val Cocoa: Elf = Elf("e11", "Cocoa", 12.00, 38, 14, false, false)
  val Mistletoe: Elf = Elf("e12", "Mistletoe", 13.50, 44, 12, false, false)
  val Frost: Elf = Elf("e13", "Frost", 11.00, 20, 13, false, false)
  val Ginger: Elf = Elf("e14", "Ginger", 14.00, 40, 12, false, true)
  val Bauble: Elf = Elf("e15", "Bauble", 15.00, 52, 9, false, false)

  // Night shift
  val Pudding: Elf = Elf("e16", "Pudding", 12.50, 38, 9, true, false)
  val Candle: Elf = Elf("e17", "Candle", 13.00, 36, 8, true, false)
  val Wick: Elf = Elf("e18", "Wick", 12.00, 40, 7, true, false)
  val Tassel: Elf = Elf("e19", "Tassel", 12.50, 42, 10, true, true)
  val Ember: Elf = Elf("e20", "Ember", 13.00, 40, 12, true, true)
  val Cinder: Elf = Elf("e21", "Cinder", 12.00, 50, 5, true, false)

  val DayElves: List[Elf] = List(Cocoa, Mistletoe, Frost, Ginger, Bauble)
  val NightElves: List[Elf] = List(Pudding, Candle, Wick, Tassel, Ember)
  val HeavyTimesheets: List[Elf] = List(Bauble, Cinder)
