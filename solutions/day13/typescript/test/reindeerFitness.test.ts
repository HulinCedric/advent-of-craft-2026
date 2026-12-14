import { describe, expect, it } from "vitest";
import type { Flight } from "../src/reindeer.ts";
import { ReindeerFitness } from "../src/reindeerFitness.ts";
import { NOW, hoursAgo } from "./fixtures.ts";

const dasherFlying = (...flights: Flight[]) => ({ name: "Dasher", healthy: true, flights });

describe("ReindeerFitness", () => {
  const fitness = new ReindeerFitness(() => NOW);

  it("lets a healthy reindeer fly", () => {
    expect(fitness.canFly({ name: "Dasher", healthy: true, flights: [] })).toBe(true);
  });

  it("grounds a sick reindeer", () => {
    expect(fitness.canFly({ name: "Comet", healthy: false, flights: [] })).toBe(false);
  });

  it("lets a reindeer that flew exactly 8 hours fly", () => {
    expect(fitness.canFly(dasherFlying({ start: hoursAgo(10), end: hoursAgo(2) }))).toBe(true);
  });

  it("grounds a reindeer that flew more than 8 hours", () => {
    expect(fitness.canFly(dasherFlying({ start: hoursAgo(11), end: hoursAgo(2) }))).toBe(false);
  });

  it("adds up minutes across flights", () => {
    const longTour = { start: hoursAgo(12), end: hoursAgo(12, 470) };
    const shortHop = { start: hoursAgo(2), end: hoursAgo(2, 50) };

    expect(fitness.canFly(dasherFlying(longTour, shortHop))).toBe(false);
  });

  it("counts only the part of a flight inside the last 24 hours", () => {
    const lateLastNight = { start: hoursAgo(26), end: hoursAgo(23) };
    const thisMorning = { start: hoursAgo(10), end: hoursAgo(10, 450) };

    expect(fitness.canFly(dasherFlying(lateLastNight, thisMorning))).toBe(false);
  });

  it("ignores a flight that ended more than 24 hours ago", () => {
    expect(fitness.canFly(dasherFlying({ start: hoursAgo(40), end: hoursAgo(30) }))).toBe(true);
  });
});
