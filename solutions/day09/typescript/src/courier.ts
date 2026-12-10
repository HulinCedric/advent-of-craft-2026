import type { Destination } from "./destination.ts";
import type { Gift } from "./gift.ts";

export interface Courier {
  readonly ledgerCode: string;
  carries(gift: Gift, destination: Destination | null): boolean;
}

export const Courier = {
  email: {
    ledgerCode: "EML",
    carries: (gift) => gift.isDigital,
  },
  drone: {
    ledgerCode: "DRN",
    carries: (gift, destination) => destination?.isNearForDeliveries === true && gift.fitsADrone,
  },
  classicSleigh: {
    ledgerCode: "SLG",
    carries: (gift, destination) =>
      destination?.isNearForDeliveries === true && gift.fitsAClassicSleigh && !gift.fitsADrone,
  },
  magicSleighForHeavyGifts: {
    ledgerCode: "SLG_MAGIC",
    carries: (gift, destination) => destination?.isNearForDeliveries === true && !gift.fitsAClassicSleigh,
  },
  magicSleighAcrossWater: {
    ledgerCode: "SLG_MAGIC",
    carries: (_gift, destination) => destination?.crossesWater === true,
  },
  magicTruck: {
    ledgerCode: "TRK_MAGIC",
    carries: (gift, destination) => gift.isDigital || destination !== null,
  },
} as const satisfies Record<string, Courier>;
