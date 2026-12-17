import { christmasSupplementFor } from "./christmasSupplement";
import type { Elf } from "./elf";
import { type Pay, pay } from "./pay";
import type { Payout } from "./payout";
import type { Payrun } from "./payrun";
import { regularRunPayoutFor } from "./regularRun";
import type { Week } from "./week";

const HOURS_PER_WEEK = 48;
const SEASONAL_BONUS = 1.1;
const NIGHT_DIFFERENTIAL = 0.8;

/** Weekly run during the peak season (November and December). */
export class PeakSeasonPayrun implements Payrun {
  payoutFor(elf: Elf, week: Week): Payout {
    return regularRunPayoutFor(elf, week, regularPay);
  }
}

function regularPay(elf: Elf, week: Week): Pay {
  const hours = Math.min(elf.loggedHours, HOURS_PER_WEEK);
  let rate = elf.baseRate * SEASONAL_BONUS;
  if (elf.worksNights) {
    rate += NIGHT_DIFFERENTIAL;
  }
  const amount = hours * rate + christmasSupplementFor(hours, week);
  return pay(elf.id, week, amount, "REG");
}
