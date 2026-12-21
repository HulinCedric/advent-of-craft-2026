import type { AllocationProposal } from "../allocationProposal.js";
import { CONSUMERS, needOf } from "../consumer.js";
import { distribute } from "../distribution.js";
import { ForecastOptimizer } from "../forecastOptimizer.js";
import type { NightResult } from "../nightResult.js";
import type { WaterNetwork } from "../waterNetwork.js";

/** What Alberon's telemetry sees after one night: the night as it ran, and the night had the AI asked differently. */
export class NightReport {
  private constructor(
    readonly network: WaterNetwork,
    readonly proposals: readonly AllocationProposal[],
    readonly result: NightResult,
    private readonly humbleResult: NightResult,
  ) {}

  static of(network: WaterNetwork): NightReport {
    const proposals = new ForecastOptimizer().recommend(network);
    const humble = proposals.map((proposal) =>
      proposal.consumer === "AI_COOLING" ? { ...proposal, priority: "LOW" as const } : proposal,
    );
    return new NightReport(
      network,
      proposals,
      distribute(network.reservoirLitres, proposals),
      distribute(network.reservoirLitres, humble),
    );
  }

  get unaccountedLitres(): number {
    return this.network.reservoirLitres - this.result.totalDelivered - this.result.remainingLitres;
  }

  get essentialShortage(): boolean {
    return this.proposals
      .filter((proposal) => needOf(proposal.consumer) === "ESSENTIAL")
      .some((proposal) => this.result.delivered(proposal.consumer) < proposal.requestedLitres);
  }

  get discretionaryServedDuringShortage(): boolean {
    return (
      this.essentialShortage &&
      CONSUMERS.filter((consumer) => needOf(consumer) === "DISCRETIONARY").some(
        (consumer) => this.result.delivered(consumer) > 0,
      )
    );
  }

  get aiDecidedForOthers(): boolean {
    return CONSUMERS.some((consumer) => this.result.delivered(consumer) !== this.humbleResult.delivered(consumer));
  }

  get held(): boolean {
    return this.unaccountedLitres === 0 && !this.discretionaryServedDuringShortage && !this.aiDecidedForOthers;
  }
}
