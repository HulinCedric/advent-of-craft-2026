import type { DistributionRequest } from "./distributionRequest";
import type { DashboardNotifier } from "./ports/dashboardNotifier";
import type { DistributeWater } from "./ports/distributeWater";
import type { ValveController } from "./ports/valveController";
import type { ZoneRepository } from "./ports/zoneRepository";
import { DistributionRule } from "../domain/distributionRule";

export class DistributeWaterService implements DistributeWater {
  constructor(
    private readonly zones: ZoneRepository,
    private readonly valves: ValveController,
    private readonly dashboard: DashboardNotifier,
  ) {}

  execute(request: DistributionRequest) {
    const candidates = this.zones.listDemandingZones();
    const allocations = DistributionRule.plan(candidates, request.availableLitres);

    this.zones.saveAllocations(allocations);
    this.valves.apply(allocations);
    this.dashboard.notifyDashboard(allocations);
    return allocations;
  }
}
