import type { DistributionRequest } from "../distributionRequest";
import type { WaterAllocation } from "../../domain/waterZone";

export interface DistributeWater {
  execute(request: DistributionRequest): WaterAllocation[];
}
