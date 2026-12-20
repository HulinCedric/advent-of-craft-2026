import type { WaterAllocation } from "../../domain/waterZone";

export interface ValveController {
  apply(allocations: readonly WaterAllocation[]): void;
}
