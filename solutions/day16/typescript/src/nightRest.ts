import type { Elf } from "./elf";
import { type Payout, refused } from "./payout";
import type { Week } from "./week";

const MINIMUM_REST_HOURS = 8;

export function nightRestRefusalFor(elf: Elf, week: Week): Payout | undefined {
  return week.hasChristmasEve() && elf.worksNights && elf.restHours < MINIMUM_REST_HOURS
    ? refused(`Not enough night rest for ${elf.id}`)
    : undefined;
}
