import { beforeEach, describe, expect, test } from "vitest";
import { DeliveryLedger } from "../src/deliveryLedger.ts";
import { DeliveryPlanner } from "../src/deliveryPlanner.ts";
import { Destination } from "../src/destination.ts";
import { Gift } from "../src/gift.ts";
import { aDestination, aDigitalGift, aParcel } from "./builders.ts";

describe("DeliveryPlanner", () => {
  let ledger: DeliveryLedger;
  let planner: DeliveryPlanner;

  beforeEach(() => {
    ledger = new DeliveryLedger(new Date(2026, 11, 24));
    planner = new DeliveryPlanner(ledger);
  });

  const ledgerLinesOf = (gift: Gift, ...codes: string[]) => codes.map((code) => `2026-12-24;${gift.id};${code}`);

  test("sends a digital gift by email", () => {
    planner.chooseDeliveryMethod(new Gift("G001", "E-book", 0, true), new Destination("Paris", 2400, false, false));

    expect(ledger.lines()).toContain("2026-12-24;G001;EML");
  });

  test("sends a light gift to a near city by classic sleigh", () => {
    const parcel = aParcel().weighing(1200).build();

    planner.chooseDeliveryMethod(parcel, aDestination().at(120).build());

    expect(ledger.lines()).toEqual(ledgerLinesOf(parcel, "SLG", "TRK_MAGIC"));
  });

  test("sends a gift across the ocean by magic sleigh", () => {
    planner.chooseDeliveryMethod(new Gift("G003", "Kite", 900, false), new Destination("Montréal", 4200, false, true));

    expect(ledger.findLastCode("G003")).not.toBeNull();
    expect(ledger.lines()).toContain("2026-12-24;G003;SLG_MAGIC");
  });

  test("flies a parcel under 1 kg to a near city by drone", () => {
    const parcel = aParcel().weighing(600).build();

    planner.chooseDeliveryMethod(parcel, aDestination().at(120).build());

    expect(ledger.lines()).toEqual(ledgerLinesOf(parcel, "DRN", "TRK_MAGIC"));
  });

  test("flies a parcel of 999 g to Kiruna at exactly 500 km", () => {
    const parcel = aParcel().weighing(999).build();

    planner.chooseDeliveryMethod(parcel, aDestination().at(500).build());

    expect(ledger.lines()).toEqual(ledgerLinesOf(parcel, "DRN", "TRK_MAGIC"));
  });

  test("flies a parcel of 0 g by drone", () => {
    const parcel = aParcel().weighing(0).build();

    planner.chooseDeliveryMethod(parcel, aDestination().at(120).build());

    expect(ledger.lines()).toEqual(ledgerLinesOf(parcel, "DRN", "TRK_MAGIC"));
  });

  test("keeps the classic sleigh for a parcel of exactly 1 kg", () => {
    const parcel = aParcel().weighing(1000).build();

    planner.chooseDeliveryMethod(parcel, aDestination().at(120).build());

    expect(ledger.lines()).toEqual(ledgerLinesOf(parcel, "SLG", "TRK_MAGIC"));
  });

  test("does not fly a digital gift", () => {
    const gift = aDigitalGift().weighing(600).build();

    planner.chooseDeliveryMethod(gift, aDestination().at(120).build());

    expect(ledger.lines()).toEqual(ledgerLinesOf(gift, "EML", "SLG", "TRK_MAGIC"));
  });

  test("does not fly a parcel to a destination that is not near", () => {
    const parcel = aParcel().weighing(600).build();

    planner.chooseDeliveryMethod(parcel, aDestination().at(501).build());

    expect(ledger.lines()).toEqual(ledgerLinesOf(parcel, "TRK_MAGIC"));
  });

  test("flies a parcel across the sea and adds the magic sleigh", () => {
    const parcel = aParcel().weighing(600).build();

    planner.chooseDeliveryMethod(parcel, aDestination().at(400).acrossTheSea().build());

    expect(ledger.lines()).toEqual(ledgerLinesOf(parcel, "DRN", "SLG_MAGIC", "TRK_MAGIC"));
  });
});
