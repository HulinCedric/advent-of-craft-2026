import type { StationHealth } from "./models.js";
import type { StationRepository } from "./stationRepository.js";

export class StationHealthService {
  constructor(private readonly repository: StationRepository) {}

  async getHealthReport(): Promise<StationHealth[]> {
    const stations = await this.repository.getAll();
    const stationIds = stations.map((station) => station.id);
    const latestMeasurements = await this.repository.getLatestMeasurements(stationIds);
    const result: StationHealth[] = [];

    for (const station of stations) {
      const latest = latestMeasurements.get(station.id);
      result.push({
        stationName: station.name,
        pressure: latest?.pressure ?? 0,
        recordedAt: latest?.recordedAt ?? null,
      });
    }

    return result;
  }
}
