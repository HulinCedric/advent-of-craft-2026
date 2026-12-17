import type { Elf } from "./elf";
import { everyRunPayoutFor } from "./everyRun";
import { type Pay, pay } from "./pay";
import { type Payout, paid } from "./payout";
import type { Payrun } from "./payrun";
import type { Week } from "./week";

const DAY_MULTIPLIER = 1.5;
const NIGHT_MULTIPLIER = 2.0;

/** Pays the timesheets that the regular runs refuse because they are above the weekly cap. */
export class OvertimePayrun implements Payrun {
  payoutFor(elf: Elf, week: Week): Payout {
    return everyRunPayoutFor(elf, week)
      ?? paid(overtimePay(elf, week));
  }
}

function overtimePay(elf: Elf, week: Week): Pay {
  const rate = elf.baseRate * (elf.worksNights ? NIGHT_MULTIPLIER : DAY_MULTIPLIER);
  return pay(elf.id, week, elf.loggedHours * rate, "OT");
}
