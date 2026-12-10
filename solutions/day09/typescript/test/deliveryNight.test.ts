import { existsSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { fileURLToPath } from "node:url";
import { expect, test } from "vitest";
import { DeliveryLedger } from "../src/deliveryLedger.ts";
import { DeliveryPlanner } from "../src/deliveryPlanner.ts";
import { Destination } from "../src/destination.ts";
import { Gift } from "../src/gift.ts";

const APPROVED = fileURLToPath(new URL("deliveryNight.approved.txt", import.meta.url));
const RECEIVED = fileURLToPath(new URL("deliveryNight.received.txt", import.meta.url));

const WEIGHTS = [0, 600, 999, 1000, 1200, 30000, 30001];
const DISTANCES = [120, 499, 500, 501, 4200];
const WATERS: [boolean, boolean][] = [[false, false], [true, false], [false, true], [true, true]];

const destinations = (): (Destination | null)[] => [
  null,
  ...DISTANCES.flatMap((distance) => WATERS.map(([sea, ocean]) => new Destination("City", distance, sea, ocean))),
];

const capitalized = (value: boolean) => (value ? "True" : "False");

const describeDestination = (destination: Destination | null) =>
  destination === null
    ? "nowhere"
    : `${destination.distanceKm}km sea=${capitalized(destination.crossesSea)} ocean=${capitalized(destination.crossesOcean)}`;

const verify = (received: string) => {
  const approved = existsSync(APPROVED) ? readFileSync(APPROVED, "utf8") : "";
  if (approved !== received) {
    writeFileSync(RECEIVED, received);
    expect.fail(`The night changed: compare ${RECEIVED} with ${APPROVED}`);
  }
  rmSync(RECEIVED, { force: true });
};

test("pins the deliveries of the night", () => {
  const ledger = new DeliveryLedger(new Date(2026, 11, 24));
  const planner = new DeliveryPlanner(ledger);
  let report = "";
  let number = 0;

  for (const digital of [false, true]) {
    for (const weight of WEIGHTS) {
      for (const destination of destinations()) {
        const gift = new Gift("G" + String(++number).padStart(3, "0"), "Gift", weight, digital);
        const before = ledger.lines().length;
        planner.chooseDeliveryMethod(gift, destination);
        const codes = ledger.lines().slice(before).map((line) => line.split(";")[2]).join(",");
        report += `${gift.id} digital=${capitalized(digital)} weight=${weight} -> ${describeDestination(destination)} : ${codes}\n`;
      }
    }
  }
  report += [...ledger.countByCode()].map(([code, count]) => `${code}=${count}`).join(", ") + "\n";

  verify(report);
});
