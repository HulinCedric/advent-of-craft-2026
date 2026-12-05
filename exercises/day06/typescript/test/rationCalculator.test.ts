import { expect, test } from "vitest";
import { dailyRationLitres } from "../src/rationCalculator.js";
import type { Elf, Workshop } from "../src/roster.js";

const toyAssembly: Workshop = { name: "Toy Assembly", kind: "ASSEMBLY", capacityLitres: 2000 };

test("a day shift elf gets 3 litres", () => {
  const pip: Elf = { name: "Pip", workshop: "Toy Assembly", role: "CRAFTSPERSON", shift: "DAY" };

  expect(dailyRationLitres(pip, toyAssembly, 1800)).toBe(3.0);
});
