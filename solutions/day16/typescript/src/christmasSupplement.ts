import type { Week } from "./week";

const PER_PAID_HOUR = 0.5;
const ON_FIRST_PAID_HOURS = 20;

export function christmasSupplementFor(paidHours: number, week: Week): number {
  return week.hasChristmasEve() ? PER_PAID_HOUR * Math.min(paidHours, ON_FIRST_PAID_HOURS) : 0;
}
