import type { Elf } from "../src/elf";
import { Week } from "../src/week";

export const PEAK_WEEK = Week.starting(2026, 12, 7);

// Day shift
export const COCOA: Elf = { id: "e11", name: "Cocoa", baseRate: 12.0, loggedHours: 38, restHours: 14, worksNights: false, onCall: false };
export const MISTLETOE: Elf = { id: "e12", name: "Mistletoe", baseRate: 13.5, loggedHours: 44, restHours: 12, worksNights: false, onCall: false };
export const FROST: Elf = { id: "e13", name: "Frost", baseRate: 11.0, loggedHours: 20, restHours: 13, worksNights: false, onCall: false };
export const GINGER: Elf = { id: "e14", name: "Ginger", baseRate: 14.0, loggedHours: 40, restHours: 12, worksNights: false, onCall: true };
export const BAUBLE: Elf = { id: "e15", name: "Bauble", baseRate: 15.0, loggedHours: 52, restHours: 9, worksNights: false, onCall: false };

// Night shift
export const PUDDING: Elf = { id: "e16", name: "Pudding", baseRate: 12.5, loggedHours: 38, restHours: 9, worksNights: true, onCall: false };
export const CANDLE: Elf = { id: "e17", name: "Candle", baseRate: 13.0, loggedHours: 36, restHours: 8, worksNights: true, onCall: false };
export const WICK: Elf = { id: "e18", name: "Wick", baseRate: 12.0, loggedHours: 40, restHours: 7, worksNights: true, onCall: false };
export const TASSEL: Elf = { id: "e19", name: "Tassel", baseRate: 12.5, loggedHours: 42, restHours: 10, worksNights: true, onCall: true };
export const EMBER: Elf = { id: "e20", name: "Ember", baseRate: 13.0, loggedHours: 40, restHours: 12, worksNights: true, onCall: true };
export const CINDER: Elf = { id: "e21", name: "Cinder", baseRate: 12.0, loggedHours: 50, restHours: 5, worksNights: true, onCall: false };

export const DAY_ELVES = [COCOA, MISTLETOE, FROST, GINGER, BAUBLE];
export const NIGHT_ELVES = [PUDDING, CANDLE, WICK, TASSEL, EMBER];
export const HEAVY_TIMESHEETS = [BAUBLE, CINDER];
