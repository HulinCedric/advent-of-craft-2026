import type { WaterAllocation } from "../../domain/waterZone";

export interface DashboardNotifier {
  notifyDashboard(allocations: readonly WaterAllocation[]): void;
}
