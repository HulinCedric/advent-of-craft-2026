import { expect, test } from "vitest";
import { dailyRationLitres } from "../src/rationCalculator.js";
import type { Elf, Workshop } from "../src/roster.js";
import { Tank } from "../src/tank.js";

// One test per rule of the missing-specs report, with its source.
const toyAssembly: Workshop = { name: "Toy Assembly", kind: "ASSEMBLY", capacityLitres: 2000 };
const forge: Workshop = { name: "Forge", kind: "FORGE", capacityLitres: 5000 };
const packingHall: Workshop = { name: "Packing Hall", kind: "PACKING", capacityLitres: 1000 };

function ration(role: Elf["role"], shift: Elf["shift"], stock: number, workshop = toyAssembly): number {
  return dailyRationLitres({ name: "Any", workshop: workshop.name, role, shift }, workshop, new Tank(workshop.capacityLitres, stock));
}

// Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
test("a craftsperson gets 3 litres per shift", () => {
  expect(ration("CRAFTSPERSON", "DAY", 1800)).toBe(3.0);
});

// Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
test("the night shift gets 50 percent more", () => {
  expect(ration("CRAFTSPERSON", "NIGHT", 1800)).toBe(4.5);
});

// Thread 1 (Hazel, 8 Oct 07:12): 2 L, the night bonus applies too
test.each([
  ["DAY", 2.0],
  ["NIGHT", 3.0],
] as const)("an apprentice gets 2 litres per shift (%s)", (shift, expected) => {
  expect(ration("APPRENTICE", shift, 1800)).toBe(expected);
});

// Thread 1 (Hazel, 8 Oct 07:12): low stock means under 30% of the tank's capacity
test("no reduction at 30 percent of capacity or above", () => {
  expect(ration("CRAFTSPERSON", "DAY", 600)).toBe(3.0);
});

// Thread 1 (Hazel, 8 Oct 07:12): proportional, half the ration at 15%
test("below 30 percent the ration is reduced proportionally", () => {
  expect(ration("CRAFTSPERSON", "DAY", 300)).toBe(1.5);
});

// Thread 1 (Hazel, 8 Oct 09:05): bonus first, then the reduction
test("the night bonus is reduced too", () => {
  expect(ration("CRAFTSPERSON", "NIGHT", 300)).toBe(2.2);
});

// Thread 1 (Hazel, 8 Oct 09:05): never below 1.5 L, even with an empty tank
test.each([60, 0])("never below the survival floor (stock %i)", stock => {
  expect(ration("CRAFTSPERSON", "DAY", stock)).toBe(1.5);
});

// Thread 1 (Hazel, 8 Oct 09:05), Santa objects (thread 2, 9 Oct), Alberon decides (thread 2, 10 Oct 09:15)
test.each([
  ["DAY", 3.0],
  ["NIGHT", 4.5],
] as const)("the forge is exempt from the reduction (%s)", (shift, expected) => {
  expect(ration("CRAFTSPERSON", shift, 100, forge)).toBe(expected);
});

// Thread 2 (Alberon, 10 Oct 09:15): always down to one tenth, not to the nearest (Santa asked, refused)
test("rounded down to one tenth of a litre", () => {
  expect(ration("CRAFTSPERSON", "DAY", 299, packingHall)).toBe(2.9);
});

// Thread 2 (Alberon, 10 Oct 09:15): broken sensors, an error, not a guess
test("a negative stock is refused", () => {
  expect(() => ration("CRAFTSPERSON", "DAY", -5)).toThrow(RangeError);
});
