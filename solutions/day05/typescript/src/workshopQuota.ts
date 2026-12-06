import type { Adjustment } from "./adjustment";

const QUOTA = 50;

export function workshopsUnderQuota(adjustments: Adjustment[]): string[] {
  const totals = new Map<string, number>();
  for (const { workshop, units } of adjustments)
    totals.set(workshop, (totals.get(workshop) ?? 0) + units);
  return [...totals]
    .filter(([, total]) => total < QUOTA)
    .map(([workshop]) => workshop)
    .sort();
}
