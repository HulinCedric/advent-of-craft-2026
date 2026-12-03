import { performance } from "node:perf_hooks";
import { FakeStationRepository } from "./fakeStationRepository.js";
import { createScenario } from "./scenarioFactory.js";
import { StationHealthService } from "./stationHealthService.js";

const stationCount = Number.parseInt(process.argv[2] ?? "100", 10);
const scenario = createScenario(stationCount);
const repository = new FakeStationRepository(
  scenario.stations,
  scenario.measurements,
  2,
);
const service = new StationHealthService(repository);
const durations: number[] = [];

for (let run = 0; run < 10; run++) {
  repository.resetCounters();
  const startedAt = performance.now();
  await service.getHealthReport();
  durations.push(performance.now() - startedAt);
}

durations.sort((left, right) => left - right);
console.log(`Stations: ${stationCount}`);
console.log(`Median duration: ${durations[Math.floor(durations.length / 2)].toFixed(2)} ms`);
console.log(`GetAllCalls: ${repository.getAllCalls}`);
console.log(`Single measurement calls: ${repository.getLatestMeasurementCalls}`);
console.log(`Batch measurement calls: ${repository.getLatestMeasurementsCalls}`);
