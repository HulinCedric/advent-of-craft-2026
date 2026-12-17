import { expect, it } from "vitest";
import type { Elf } from "../src/elf";
import { NightShiftPayrun } from "../src/nightShiftPayrun";
import { OvertimePayrun } from "../src/overtimePayrun";
import { PeakSeasonPayrun } from "../src/peakSeasonPayrun";
import { StandardPayrun } from "../src/standardPayrun";
import { Week } from "../src/week";

const ANY_WEEK = Week.starting(2026, 12, 7);

it.each([new StandardPayrun(), new NightShiftPayrun(), new PeakSeasonPayrun(), new OvertimePayrun()])(
  "every run refuses an elf without a valid contract",
  (payrun) => {
    const noContract: Elf = { id: "e11", name: "Cocoa", baseRate: 0, loggedHours: 38, restHours: 14, worksNights: false, onCall: false };

    expect(payrun.payoutFor(noContract, ANY_WEEK)).toEqual({ refused: "No valid contract for e11" });
  },
);
