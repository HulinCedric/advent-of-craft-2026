import { Courier } from "./courier.ts";
import type { DeliveryLedger } from "./deliveryLedger.ts";
import type { Destination } from "./destination.ts";
import type { Gift } from "./gift.ts";

const COURIERS: readonly Courier[] = [
  Courier.email,
  Courier.drone,
  Courier.classicSleigh,
  Courier.magicSleighForHeavyGifts,
  Courier.magicSleighAcrossWater,
  Courier.magicTruck,
];

export class DeliveryPlanner {
  private readonly ledger: DeliveryLedger;
  verbose = false;

  constructor(ledger: DeliveryLedger) {
    this.ledger = ledger;
  }

  chooseDeliveryMethod(gift: Gift | null, destination: Destination | null): void {
    if (gift === null) return;
    this.recordCouriers(gift, destination);
    this.reportWhenSkipped(gift, destination);
  }

  private recordCouriers(gift: Gift, destination: Destination | null): void {
    COURIERS
      .filter((courier) => courier.carries(gift, destination))
      .forEach((courier) => this.ledger.record(gift, courier.ledgerCode));
  }

  private reportWhenSkipped(gift: Gift, destination: Destination | null): void {
    if (this.verbose && !Courier.magicTruck.carries(gift, destination)) {
      console.log("No destination for " + gift.id + ", skipped");
    }
  }
}
