import { DeliveryLedger } from "./deliveryLedger.ts";
import { DeliveryPlanner } from "./deliveryPlanner.ts";
import { Destination } from "./destination.ts";
import { Gift } from "./gift.ts";

const ledger = new DeliveryLedger(new Date(2026, 11, 24));
const planner = new DeliveryPlanner(ledger);
planner.verbose = true;

planner.chooseDeliveryMethod(new Gift("G001", "Wooden train", 1200, false), new Destination("Rovaniemi", 120, false, false));
planner.chooseDeliveryMethod(new Gift("G002", "Snow globe", 800, false), new Destination("Montréal", 4200, false, true));
planner.chooseDeliveryMethod(new Gift("G003", "Video game", 0, true), null);
planner.chooseDeliveryMethod(new Gift("G004", "Rocking horse", 32000, false), new Destination("Tromsø", 380, false, false));

for (const line of ledger.lines()) {
  console.log(line);
}
console.log([...ledger.countByCode()].map(([code, count]) => code + "=" + count).join(", "));
