import type { DashboardNotifier } from "../../application/ports/dashboardNotifier";
import type { WaterAllocation } from "../../domain/waterZone";
import { AllocationNotificationPolicy } from "../../dashboard/domain/allocationNotificationPolicy";

export class ConsoleDashboardNotifier implements DashboardNotifier {
  constructor(private readonly output: (line: string) => void = console.log) {}

  notifyDashboard(allocations: readonly WaterAllocation[]): void {
    const policy = new AllocationNotificationPolicy();
    for (const notification of policy.forAllocations(allocations)) {
      this.output(
        `Tableau de bord : ${notification.zone}, ${notification.litres} L (${notification.priority})`,
      );
    }
  }
}
