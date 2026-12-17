import type { Elf } from "./elf";
import { type Pay, pay } from "./pay";
import { type Payout, paid, refused } from "./payout";
import type { Week } from "./week";

const MINIMUM_REST_HOURS = 11;
const DAY_MULTIPLIER = 2.0;
const NIGHT_MULTIPLIER = 3.0;

export function onCallPayoutFor(elf: Elf, week: Week): Payout | undefined {
  if (!(elf.onCall && week.hasChristmasEve())) {
    return undefined;
  }
  if (elf.restHours < MINIMUM_REST_HOURS) {
    return refused(`Not enough rest for ${elf.id}`);
  }
  return paid(onCall(elf, week));
}

function onCall(elf: Elf, week: Week): Pay {
  const multiplier = elf.worksNights ? NIGHT_MULTIPLIER : DAY_MULTIPLIER;
  return pay(elf.id, week, elf.loggedHours * elf.baseRate * multiplier, "ON-CALL");
}
