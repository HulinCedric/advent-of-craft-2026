import { performance } from "node:perf_hooks";
import { FakeStationRepository } from "./fakeStationRepository.js";
import { createScenario } from "./scenarioFactory.js";
import { StationHealthService } from "./stationHealthService.js";

for (const stationCount of [10, 100, 1_000]) {
  const scenario = createScenario(stationCount);
  const repository = new FakeStationRepository(scenario.stations, scenario.measurements);
  const service = new StationHealthService(repository);

  for (let run = 0; run < 5; run++) {
    await service.getHealthReport();
  }

  repository.resetCounters();
  const startedAt = performance.now();
  for (let run = 0; run < 20; run++) {
    await service.getHealthReport();
  }
  const elapsedMs = performance.now() - startedAt;

  console.log(
    `${stationCount} stations: ${(20_000 / elapsedMs).toFixed(2)} reports/s, ` +
      `${repository.getLatestMeasurementCalls} single measurement calls`,
  );
}
