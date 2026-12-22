import type { WaterAllocation, WaterZone } from "../../domain/waterZone";

export interface ZoneRepository {
  listDemandingZones(): WaterZone[];
  saveAllocations(allocations: readonly WaterAllocation[]): void;
}
