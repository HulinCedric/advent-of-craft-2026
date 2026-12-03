import type { Measurement, Station } from "./models.js";

export interface StationRepository {
  getAll(): Promise<Station[]>;
  getLatestMeasurement(stationId: string): Promise<Measurement | undefined>;
  getLatestMeasurements(stationIds: string[]): Promise<Map<string, Measurement>>;
}
