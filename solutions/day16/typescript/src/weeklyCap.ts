import type { Elf } from "./elf";
import { type Payout, refused } from "./payout";

export const WEEKLY_CAP_HOURS = 48;

export function weeklyCapRefusalFor(elf: Elf): Payout | undefined {
  return elf.loggedHours > WEEKLY_CAP_HOURS ? refused(`Timesheet above weekly cap for ${elf.id}`) : undefined;
}
