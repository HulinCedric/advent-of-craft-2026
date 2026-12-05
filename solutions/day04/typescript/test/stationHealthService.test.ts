import { describe, expect, it } from "vitest";
import { FakeStationRepository } from "../src/fakeStationRepository.js";
import { createScenario } from "../src/scenarioFactory.js";
import { StationHealthService } from "../src/stationHealthService.js";

describe("StationHealthService", () => {
  it("builds a health report for every station", async () => {
    const scenario = createScenario(3);
    const repository = new FakeStationRepository(
      scenario.stations,
      scenario.measurements,
    );

    const report = await new StationHealthService(repository).getHealthReport();

    expect(report).toHaveLength(3);
    expect(report.every((health) => health.pressure === 4.2)).toBe(true);
  });

  it("keeps station names and order when only some have measurements", async () => {
    const dry = { id: "dry-station", name: "Dry station" };
    const pumping = { id: "pumping-station", name: "Pumping station" };
    const recordedAt = "2026-12-24T08:00:00.000Z";
    const repository = new FakeStationRepository(
      [dry, pumping],
      new Map([[pumping.id, { stationId: pumping.id, pressure: 4.2, recordedAt }]]),
    );

    const report = await new StationHealthService(repository).getHealthReport();

    expect(report).toEqual([
      { stationName: "Dry station", pressure: 0, recordedAt: null },
      { stationName: "Pumping station", pressure: 4.2, recordedAt },
    ]);
  });

  it("keeps zero pressure when a measurement is missing", async () => {
    const station = { id: "dry-station", name: "Dry station" };
    const repository = new FakeStationRepository([station], new Map());

    const report = await new StationHealthService(repository).getHealthReport();

    expect(report).toEqual([
      { stationName: "Dry station", pressure: 0, recordedAt: null },
    ]);
  });
});
