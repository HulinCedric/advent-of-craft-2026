import type { WaterAllocation } from "../../domain/waterZone";

export interface Notification {
  zone: string;
  litres: number;
  priority: string;
}

export class AllocationNotificationPolicy {
  forAllocations(allocations: readonly WaterAllocation[]): Notification[] {
    return allocations.map((allocation) => ({
      zone: allocation.zoneName,
      litres: allocation.litres,
      priority: allocation.priority === 1 ? "RepairWorkshop" : "NonEssential",
    }));
  }
}
