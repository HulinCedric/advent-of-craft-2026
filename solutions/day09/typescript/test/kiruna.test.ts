import { describe, expect, test } from "vitest";
import { DeliveryLedger } from "../src/deliveryLedger.ts";
import { DeliveryPlanner } from "../src/deliveryPlanner.ts";
import { Destination } from "../src/destination.ts";
import { Gift } from "../src/gift.ts";
import { aDestination } from "./builders.ts";

describe("Kiruna", () => {
  test("loads a sleigh for a parcel to Kiruna at exactly 500 km", () => {
    const ledger = new DeliveryLedger(new Date(2026, 11, 24));
    const planner = new DeliveryPlanner(ledger);

    planner.chooseDeliveryMethod(new Gift("G042", "Wooden train", 1200, false), new Destination("Kiruna", 500, false, false));

    expect(ledger.lines()).toEqual(["2026-12-24;G042;SLG", "2026-12-24;G042;TRK_MAGIC"]);
  });

  test("Destination.isNear keeps the Workshop Map limit", () => {
    expect(new Destination("Kiruna", 500, false, false).isNear()).toBe(false);
  });

  test("Kiruna is near for deliveries", () => {
    expect(aDestination().at(500).build().isNearForDeliveries).toBe(true);
  });
});
