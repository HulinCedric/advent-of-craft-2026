#![allow(dead_code)]

use elf_payroll::elf::Elf;
use elf_payroll::week::Week;

pub fn peak_week() -> Week {
    Week::starting(2026, 12, 7)
}

pub fn day_elves() -> Vec<Elf> {
    vec![
        Elf::new("e11", "Cocoa", 12.00, 38.0, 14.0, false, false),
        Elf::new("e12", "Mistletoe", 13.50, 44.0, 12.0, false, false),
        Elf::new("e13", "Frost", 11.00, 20.0, 13.0, false, false),
        Elf::new("e14", "Ginger", 14.00, 40.0, 12.0, false, true),
        bauble(),
    ]
}

pub fn night_elves() -> Vec<Elf> {
    vec![
        Elf::new("e16", "Pudding", 12.50, 38.0, 9.0, true, false),
        Elf::new("e17", "Candle", 13.00, 36.0, 8.0, true, false),
        Elf::new("e18", "Wick", 12.00, 40.0, 7.0, true, false),
        Elf::new("e19", "Tassel", 12.50, 42.0, 10.0, true, true),
        Elf::new("e20", "Ember", 13.00, 40.0, 12.0, true, true),
    ]
}

pub fn heavy_timesheets() -> Vec<Elf> {
    vec![
        bauble(),
        Elf::new("e21", "Cinder", 12.00, 50.0, 5.0, true, false),
    ]
}

fn bauble() -> Elf {
    Elf::new("e15", "Bauble", 15.00, 52.0, 9.0, false, false)
}
