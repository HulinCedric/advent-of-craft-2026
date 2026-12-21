import { test } from "@fast-check/vitest";
import { describe, expect } from "vitest";
import { distribute } from "../src/distribution.js";
import { proposals, reservoirs } from "./generators.js";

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
});
