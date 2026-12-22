import type { DashboardNotifier } from "../../application/ports/dashboardNotifier";
import { ZonePriority, type WaterAllocation } from "../../domain/waterZone";
import { AllocationNotificationPolicy, type ZoneSupply } from "../domain/allocationNotificationPolicy";

export class ConsoleDashboardNotifier implements DashboardNotifier {
  constructor(private readonly output: (line: string) => void = console.log) {}

  notifyDashboard(allocations: readonly WaterAllocation[]): void {
    const supplies: ZoneSupply[] = allocations.map((allocation) => ({
      zone: allocation.zoneName,
      litres: allocation.litres,
      priority: allocation.priority === ZonePriority.RepairWorkshop
        ? "RepairWorkshop"
        : "NonEssential",
    }));
    const policy = new AllocationNotificationPolicy();
    for (const notification of policy.forAllocations(supplies)) {
      this.output(
        `Tableau de bord : ${notification.zone}, ${notification.litres} L (${notification.priority})`,
      );
    }
  }
}
