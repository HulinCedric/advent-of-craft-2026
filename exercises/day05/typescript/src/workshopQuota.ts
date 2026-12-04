import type { Adjustment } from "./adjustment";

export function workshopsUnderQuota(adjustments: Adjustment[]): string[] {
  const under: string[] = [];
  for (const a of adjustments)
    if (a.units < 50) under.push(a.workshop);
  return under;
}
