import { distribute } from "./distribution.js";
import type { NightResult } from "./nightResult.js";
import type { Optimizer } from "./optimizer.js";
import type { WaterNetwork } from "./waterNetwork.js";

export class ChristmasTown {
  constructor(private readonly optimizer: Optimizer) {}

  night(network: WaterNetwork): NightResult {
    const proposals = this.optimizer.recommend(network);
    return distribute(network.reservoirLitres, proposals);
  }
}
