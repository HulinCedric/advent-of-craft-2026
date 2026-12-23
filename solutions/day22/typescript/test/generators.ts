import { fc } from "@fast-check/vitest";
import type { AllocationProposal } from "../src/allocationProposal.js";
import type { Consumer } from "../src/consumer.js";
import { PRIORITIES } from "../src/priority.js";
import type { Reading, WaterNetwork } from "../src/waterNetwork.js";

const litres = fc.integer({ min: 0, max: 10_000 });

/** From 0 to 20,000 litres. */
export const reservoirs: fc.Arbitrary<number> = fc.integer({ min: 0, max: 20_000 });

/** One proposal per consumer, any quantity, any priority. */
export const proposals: fc.Arbitrary<AllocationProposal[]> = fc.tuple(
  proposal("HOMES"),
  proposal("REPAIRS"),
  proposal("FACTORY"),
  proposal("AI_COOLING"),
);

/** A whole night in town: a reservoir and last night's meters. */
export const networks: fc.Arbitrary<WaterNetwork> = fc.record({
  reservoirLitres: reservoirs,
  readings: fc.tuple(reading("HOMES"), reading("REPAIRS"), reading("FACTORY"), reading("AI_COOLING")),
});

function proposal(consumer: Consumer): fc.Arbitrary<AllocationProposal> {
  return fc.record({
    consumer: fc.constant(consumer),
    requestedLitres: litres,
    priority: fc.constantFrom(...PRIORITIES),
  });
}

function reading(consumer: Consumer): fc.Arbitrary<Reading> {
  return fc.record({ consumer: fc.constant(consumer), litres });
}
