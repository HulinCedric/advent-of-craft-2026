import type { AllocationProposal } from "./allocationProposal.js";
import type { Consumer } from "./consumer.js";
import { NightResult } from "./nightResult.js";
import { PRIORITIES, type Priority } from "./priority.js";

export function distribute(reservoirLitres: number, proposals: readonly AllocationProposal[]): NightResult {
  const tiers = new Map<Priority, AllocationProposal[]>();
  [...proposals]
    .sort((a, b) => PRIORITIES.indexOf(a.priority) - PRIORITIES.indexOf(b.priority))
    .forEach((proposal) => tiers.set(proposal.priority, [...(tiers.get(proposal.priority) ?? []), proposal]));

  const deliveries = new Map<Consumer, number>();
  let remaining = reservoirLitres;

  for (const tier of tiers.values()) {
    const tierDemand = tier.reduce((sum, proposal) => sum + proposal.requestedLitres, 0);
    if (tierDemand <= remaining) {
      tier.forEach((proposal) => deliveries.set(proposal.consumer, proposal.requestedLitres));
      remaining -= tierDemand;
    } else {
      // Not enough for this tier: share what is left fairly, in proportion to each request.
      for (const proposal of tier) {
        const share = Math.round((remaining * proposal.requestedLitres) / tierDemand);
        deliveries.set(proposal.consumer, share);
      }
      remaining = 0;
    }
  }

  return new NightResult(deliveries, remaining);
}
