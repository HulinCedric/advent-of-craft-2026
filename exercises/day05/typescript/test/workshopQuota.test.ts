import { describe, expect, it } from "vitest";
import type { Adjustment } from "../src/adjustment";
import { workshopsUnderQuota } from "../src/workshopQuota";

const adj = (workshop: string, units: number): Adjustment => ({ workshop, units });

describe("workshopsUnderQuota", () => {
  it("a workshop that produced less than fifty units is under quota", () => {
    expect(workshopsUnderQuota([adj("Doll Shop", 30)])).toEqual(["Doll Shop"]);
  });

  it("a workshop that produced fifty units is not under quota", () => {
    expect(workshopsUnderQuota([adj("Doll Shop", 50)])).toEqual([]);
  });

  // TODO: scenario - workshops under quota come out sorted by name: Train Shop 10, Doll Shop 20, Kite Shop 30 -> Doll Shop, Kite Shop, Train Shop
  // TODO: scenario - adjustments of the same workshop are added up, returns (negative units) included: Train Shop 30, Kite Shop 60, Train Shop 30, Kite Shop -25 -> Kite Shop
});
