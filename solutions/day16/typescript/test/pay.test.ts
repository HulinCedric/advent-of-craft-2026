import { expect, it } from "vitest";
import { pay } from "../src/pay";
import { Week } from "../src/week";

const ANY_WEEK = Week.starting(2026, 12, 7);

it.each([
  [0.125, 0.13],
  [0.124, 0.12],
  [456.0, 456.0],
])("a pay of %f is rounded half up to %f", (amount, rounded) => {
  expect(pay("e11", ANY_WEEK, amount, "REG").amount).toBe(rounded);
});
