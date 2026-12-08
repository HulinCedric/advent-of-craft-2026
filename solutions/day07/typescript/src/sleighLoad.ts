import type { Gift } from "./gift";

export const LIMIT_PER_REINDEER_KG = 100;

export function totalWeight(gifts: Gift[]): number {
  return gifts.reduce((sum, g) => sum + g.kg, 0);
}

export function isOverloaded(totalKg: number, reindeerCount: number): boolean {
  return totalKg > LIMIT_PER_REINDEER_KG * reindeerCount;
}

export function printLoad(gifts: Gift[], reindeerCount: number): void {
  gifts.forEach((g) => console.log(g.name + " " + format(g.kg) + "kg"));

  const total = totalWeight(gifts);

  const verdict = isOverloaded(total, reindeerCount) ? "OVERLOAD" : "OK " + format(total);

  console.log(verdict);
}

function format(value: number): string {
  return Number.isInteger(value) ? value.toFixed(1) : String(value);
}
