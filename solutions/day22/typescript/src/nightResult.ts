import type { Consumer } from "./consumer.js";

export class NightResult {
  readonly deliveries: ReadonlyMap<Consumer, number>;

  constructor(
    deliveries: ReadonlyMap<Consumer, number>,
    readonly remainingLitres: number,
  ) {
    this.deliveries = new Map(deliveries);
  }

  delivered(consumer: Consumer): number {
    return this.deliveries.get(consumer) ?? 0;
  }

  get totalDelivered(): number {
    let total = 0;
    for (const litres of this.deliveries.values()) {
      total += litres;
    }
    return total;
  }
}
