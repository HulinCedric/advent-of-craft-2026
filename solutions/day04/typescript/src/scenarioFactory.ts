import type { Measurement, Station } from "./models.js";

export interface Scenario {
  stations: Station[];
  measurements: Map<string, Measurement>;
}

export function createScenario(stationCount: number): Scenario {
  const recordedAt = "2026-12-24T08:00:00.000Z";
  const stations = Array.from({ length: stationCount }, (_, index) => {
    const number = index + 1;
    return {
      id: `00000000-0000-0000-0000-${number.toString().padStart(12, "0")}`,
      name: `Station ${number}`,
    };
  });
  const measurements = new Map(
    stations.map((station) => [
      station.id,
      { stationId: station.id, pressure: 4.2, recordedAt },
    ]),
  );

  return { stations, measurements };
}
