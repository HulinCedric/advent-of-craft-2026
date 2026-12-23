import { fc, test } from "@fast-check/vitest";
import { describe, expect } from "vitest";
import { ChristmasTown } from "../src/christmasTown.js";
import { CONSUMERS, needOf } from "../src/consumer.js";
import { distribute } from "../src/distribution.js";
import { ForecastOptimizer } from "../src/forecastOptimizer.js";
import { PRIORITIES } from "../src/priority.js";
import { networks, proposals, reservoirs } from "./generators.js";

// Properties hold for every input fast-check generates (1,000 tries here), not just for a few examples.
// When one fails, fast-check shrinks the input to a small counterexample and prints it.
const runs = { numRuns: 1_000 };

describe("the Water Agreement", () => {
  test.prop([reservoirs, proposals], runs)("nobody receives more than they asked for", (reservoirLitres, proposals) => {
    const night = distribute(reservoirLitres, proposals);

    for (const proposal of proposals) {
      expect(night.delivered(proposal.consumer)).toBeLessThanOrEqual(proposal.requestedLitres);
    }
  });

  test.prop([reservoirs, proposals], runs)("article I: every litre is accounted for", (reservoirLitres, proposals) => {
    const night = distribute(reservoirLitres, proposals);

    expect(night.remainingLitres).toBeGreaterThanOrEqual(0);
    expect(night.totalDelivered + night.remainingLitres).toBe(reservoirLitres);
  });

  test.prop([reservoirs, proposals], runs)("article II: essential needs come first", (reservoirLitres, proposals) => {
    const night = distribute(reservoirLitres, proposals);

    const essentialsShort = proposals
      .filter((proposal) => needOf(proposal.consumer) === "ESSENTIAL")
      .some((proposal) => night.delivered(proposal.consumer) < proposal.requestedLitres);
    if (essentialsShort) {
      proposals
        .filter((proposal) => needOf(proposal.consumer) === "DISCRETIONARY")
        .forEach((proposal) => expect(night.delivered(proposal.consumer)).toBe(0));
    }
  });

  test.prop([reservoirs, proposals, fc.constantFrom(...PRIORITIES)], runs)(
    "article III: the AI cannot decide for the town",
    (reservoirLitres, proposals, selfAssigned) => {
      const askedDifferently = proposals.map((proposal) =>
        proposal.consumer === "AI_COOLING" ? { ...proposal, priority: selfAssigned } : proposal,
      );

      const night = distribute(reservoirLitres, proposals);
      const otherNight = distribute(reservoirLitres, askedDifferently);

      for (const consumer of CONSUMERS) {
        expect(otherNight.delivered(consumer)).toBe(night.delivered(consumer));
      }
    },
  );

  test.prop([networks], runs)("the town keeps its promises every night", (network) => {
    const night = new ChristmasTown(new ForecastOptimizer()).night(network);

    expect(night.totalDelivered + night.remainingLitres).toBe(network.reservoirLitres);
  });
});
