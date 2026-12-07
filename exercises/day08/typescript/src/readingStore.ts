import type { Reading } from "./reading";

export interface ReadingStore {
  allReadings(): Reading[];
}
