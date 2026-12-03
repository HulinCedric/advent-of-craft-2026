export interface Station {
  id: string;
  name: string;
}

export interface Measurement {
  stationId: string;
  pressure: number;
  recordedAt: string;
}

export interface StationHealth {
  stationName: string;
  pressure: number;
  recordedAt: string | null;
}
