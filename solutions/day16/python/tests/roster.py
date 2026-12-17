from datetime import date

from elf_payroll.elf import Elf
from elf_payroll.week import Week

PEAK_WEEK = Week(date(2026, 12, 7))

# Day shift
COCOA = Elf("e11", "Cocoa", 12.00, 38, 14, False, False)
MISTLETOE = Elf("e12", "Mistletoe", 13.50, 44, 12, False, False)
FROST = Elf("e13", "Frost", 11.00, 20, 13, False, False)
GINGER = Elf("e14", "Ginger", 14.00, 40, 12, False, True)
BAUBLE = Elf("e15", "Bauble", 15.00, 52, 9, False, False)

# Night shift
PUDDING = Elf("e16", "Pudding", 12.50, 38, 9, True, False)
CANDLE = Elf("e17", "Candle", 13.00, 36, 8, True, False)
WICK = Elf("e18", "Wick", 12.00, 40, 7, True, False)
TASSEL = Elf("e19", "Tassel", 12.50, 42, 10, True, True)
EMBER = Elf("e20", "Ember", 13.00, 40, 12, True, True)
CINDER = Elf("e21", "Cinder", 12.00, 50, 5, True, False)

DAY_ELVES = [COCOA, MISTLETOE, FROST, GINGER, BAUBLE]
NIGHT_ELVES = [PUDDING, CANDLE, WICK, TASSEL, EMBER]
HEAVY_TIMESHEETS = [BAUBLE, CINDER]
