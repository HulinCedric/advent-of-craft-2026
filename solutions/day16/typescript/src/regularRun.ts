import type { Elf } from "./elf";
import { everyRunPayoutFor } from "./everyRun";
import { nightRestRefusalFor } from "./nightRest";
import type { Pay } from "./pay";
import { type Payout, paid } from "./payout";
import type { Week } from "./week";
import { weeklyCapRefusalFor } from "./weeklyCap";

export function regularRunPayoutFor(elf: Elf, week: Week, regularPay: (elf: Elf, week: Week) => Pay): Payout {
  return everyRunPayoutFor(elf, week)
    ?? nightRestRefusalFor(elf, week)
    ?? weeklyCapRefusalFor(elf)
    ?? paid(regularPay(elf, week));
}
