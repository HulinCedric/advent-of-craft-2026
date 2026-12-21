import type { AllocationProposal } from "./allocationProposal.js";
import type { WaterNetwork } from "./waterNetwork.js";

export interface Optimizer {
  recommend(network: WaterNetwork): AllocationProposal[];
}
