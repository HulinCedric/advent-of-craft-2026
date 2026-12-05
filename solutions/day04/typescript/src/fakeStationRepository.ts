import type { Measurement, Station } from "./models.js";
import type { StationRepository } from "./stationRepository.js";

export class FakeStationRepository implements StationRepository {
  getAllCalls = 0;
  getLatestMeasurementCalls = 0;
  getLatestMeasurementsCalls = 0;

  constructor(
    private readonly stations: Station[],
    private readonly measurements: Map<string, Measurement>,
    private readonly artificialLatencyMs = 0,
  ) {}

  async getAll(): Promise<Station[]> {
    this.getAllCalls++;
    await this.pause();
    return this.stations;
  }

  async getLatestMeasurement(stationId: string): Promise<Measurement | undefined> {
    this.getLatestMeasurementCalls++;
    await this.pause();
    return this.measurements.get(stationId);
  }

  async getLatestMeasurements(stationIds: string[]): Promise<Map<string, Measurement>> {
    this.getLatestMeasurementsCalls++;
    await this.pause();

    const result = new Map<string, Measurement>();
    for (const stationId of stationIds) {
      const measurement = this.measurements.get(stationId);
      if (measurement) {
        result.set(stationId, measurement);
      }
    }
    return result;
  }

  resetCounters(): void {
    this.getAllCalls = 0;
    this.getLatestMeasurementCalls = 0;
    this.getLatestMeasurementsCalls = 0;
  }

  private async pause(): Promise<void> {
    if (this.artificialLatencyMs > 0) {
      await new Promise<void>((resolve) => setTimeout(resolve, this.artificialLatencyMs));
    }
  }
}
