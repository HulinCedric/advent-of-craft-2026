package com.christmastown.payroll;

import java.time.LocalDate;
import java.util.List;

final class Roster {

    static final Week PEAK_WEEK = new Week(LocalDate.of(2026, 12, 7));

    // Day shift
    static final Elf COCOA = new Elf("e11", "Cocoa", 12.00, 38, 14, false, false);
    static final Elf MISTLETOE = new Elf("e12", "Mistletoe", 13.50, 44, 12, false, false);
    static final Elf FROST = new Elf("e13", "Frost", 11.00, 20, 13, false, false);
    static final Elf GINGER = new Elf("e14", "Ginger", 14.00, 40, 12, false, true);
    static final Elf BAUBLE = new Elf("e15", "Bauble", 15.00, 52, 9, false, false);

    // Night shift
    static final Elf PUDDING = new Elf("e16", "Pudding", 12.50, 38, 9, true, false);
    static final Elf CANDLE = new Elf("e17", "Candle", 13.00, 36, 8, true, false);
    static final Elf WICK = new Elf("e18", "Wick", 12.00, 40, 7, true, false);
    static final Elf TASSEL = new Elf("e19", "Tassel", 12.50, 42, 10, true, true);
    static final Elf EMBER = new Elf("e20", "Ember", 13.00, 40, 12, true, true);
    static final Elf CINDER = new Elf("e21", "Cinder", 12.00, 50, 5, true, false);

    static final List<Elf> DAY_ELVES = List.of(COCOA, MISTLETOE, FROST, GINGER, BAUBLE);
    static final List<Elf> NIGHT_ELVES = List.of(PUDDING, CANDLE, WICK, TASSEL, EMBER);
    static final List<Elf> HEAVY_TIMESHEETS = List.of(BAUBLE, CINDER);

    private Roster() {
    }
}
