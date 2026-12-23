import type { Consumer } from "./consumer.js";

/** What a consumer's meter recorded last night, in litres. */
export interface Reading {
  readonly consumer: Consumer;
  readonly litres: number;
}

export interface WaterNetwork {
  readonly reservoirLitres: number;
  readonly readings: readonly Reading[];
}

export function lastNight(network: WaterNetwork, consumer: Consumer): number {
  return network.readings
    .filter((reading) => reading.consumer === consumer)
    .reduce((sum, reading) => sum + reading.litres, 0);
}
