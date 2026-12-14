import type { DashboardNotifier } from "../../application/ports/dashboardNotifier";
import type { WaterAllocation } from "../../domain/waterZone";

export class ConsoleDashboardNotifier implements DashboardNotifier {
  notifyDashboard(allocations: readonly WaterAllocation[]): void {
    console.log(`Tableau de bord mis à jour : ${allocations.length} zones alimentées.`);
  }
}
