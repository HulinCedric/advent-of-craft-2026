package com.christmastown.payroll

import java.time.LocalDate

object Roster {
    val PEAK_WEEK = Week(LocalDate.of(2026, 12, 7))

    // Day shift
    val COCOA = Elf("e11", "Cocoa", 12.00, 38.0, 14.0, worksNights = false, onCall = false)
    val MISTLETOE = Elf("e12", "Mistletoe", 13.50, 44.0, 12.0, worksNights = false, onCall = false)
    val FROST = Elf("e13", "Frost", 11.00, 20.0, 13.0, worksNights = false, onCall = false)
    val GINGER = Elf("e14", "Ginger", 14.00, 40.0, 12.0, worksNights = false, onCall = true)
    val BAUBLE = Elf("e15", "Bauble", 15.00, 52.0, 9.0, worksNights = false, onCall = false)

    // Night shift
    val PUDDING = Elf("e16", "Pudding", 12.50, 38.0, 9.0, worksNights = true, onCall = false)
    val CANDLE = Elf("e17", "Candle", 13.00, 36.0, 8.0, worksNights = true, onCall = false)
    val WICK = Elf("e18", "Wick", 12.00, 40.0, 7.0, worksNights = true, onCall = false)
    val TASSEL = Elf("e19", "Tassel", 12.50, 42.0, 10.0, worksNights = true, onCall = true)
    val EMBER = Elf("e20", "Ember", 13.00, 40.0, 12.0, worksNights = true, onCall = true)
    val CINDER = Elf("e21", "Cinder", 12.00, 50.0, 5.0, worksNights = true, onCall = false)

    val DAY_ELVES = listOf(COCOA, MISTLETOE, FROST, GINGER, BAUBLE)
    val NIGHT_ELVES = listOf(PUDDING, CANDLE, WICK, TASSEL, EMBER)
    val HEAVY_TIMESHEETS = listOf(BAUBLE, CINDER)
}
