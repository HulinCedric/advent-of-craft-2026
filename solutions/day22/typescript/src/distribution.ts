import type { AllocationProposal } from "./allocationProposal.js";
import { needOf, type Consumer, type Need } from "./consumer.js";
import { NightResult } from "./nightResult.js";

const SERVING_ORDER: readonly Need[] = ["ESSENTIAL", "DISCRETIONARY"];

export function distribute(reservoirLitres: number, proposals: readonly AllocationProposal[]): NightResult {
  const deliveries = new Map<Consumer, number>();
  let remaining = reservoirLitres;

  for (const need of SERVING_ORDER) {
    const tier = tierOf(need, proposals);
    const shortTier = demandOf(tier) > remaining;
    const served = serve(tier, remaining);
    served.forEach((litres, consumer) => deliveries.set(consumer, litres));
    remaining -= totalOf(served);
    if (shortTier) {
      break;
    }
  }

  return new NightResult(deliveries, remaining);
}

function tierOf(need: Need, proposals: readonly AllocationProposal[]): AllocationProposal[] {
  return proposals.filter((proposal) => needOf(proposal.consumer) === need);
}

function demandOf(tier: readonly AllocationProposal[]): number {
  return tier.reduce((sum, proposal) => sum + proposal.requestedLitres, 0);
}

function serve(tier: readonly AllocationProposal[], available: number): Map<Consumer, number> {
  const demand = demandOf(tier);
  return new Map(
    tier.map((proposal) => [
      proposal.consumer,
      demand <= available ? proposal.requestedLitres : shareRoundedDown(available, proposal.requestedLitres, demand),
    ]),
  );
}

function totalOf(served: ReadonlyMap<Consumer, number>): number {
  return [...served.values()].reduce((sum, litres) => sum + litres, 0);
}

function shareRoundedDown(available: number, requested: number, demand: number): number {
  return Math.floor((available * requested) / demand);
}
