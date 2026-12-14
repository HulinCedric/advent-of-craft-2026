import { describe, expect, it } from "vitest";
import type { Reindeer } from "../src/reindeer.ts";
import { ReindeerFitness } from "../src/reindeerFitness.ts";
import { TeamPlanner } from "../src/teamPlanner.ts";
import { NOW, hoursAgo } from "./fixtures.ts";

const healthyStable = (size: number): Reindeer[] =>
  Array.from({ length: size }, (_, i) => ({ name: `Reindeer ${i + 1}`, healthy: true, flights: [] }));

describe("TeamPlanner", () => {
  const planner = new TeamPlanner(new ReindeerFitness(() => NOW));

  it("harnesses nine reindeer", () => {
    expect(planner.harness(healthyStable(10))).toHaveLength(9);
  });

  it("leaves a sick reindeer in the stable", () => {
    const comet = { name: "Comet", healthy: false, flights: [] };
    const team = planner.harness([comet, ...healthyStable(9)]);

    expect(team).not.toContain(comet);
    expect(team).toHaveLength(9);
  });

  it("leaves a tired reindeer in the stable", () => {
    const yesterdaysTestTour = { start: hoursAgo(20), end: hoursAgo(11) };
    const dasher = { name: "Dasher", healthy: true, flights: [yesterdaysTestTour] };
    const team = planner.harness([dasher, ...healthyStable(9)]);

    expect(team).not.toContain(dasher);
    expect(team).toHaveLength(9);
  });

  it("refuses to leave with fewer than nine", () => {
    expect(() => planner.harness(healthyStable(8))).toThrow();
  });
});
