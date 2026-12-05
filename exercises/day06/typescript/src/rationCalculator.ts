import type { Elf, Workshop } from "./roster.js";

const LITRES_PER_SHIFT = 3.0;

export function dailyRationLitres(elf: Elf, workshop: Workshop, stockLitres: number): number {
  return LITRES_PER_SHIFT;
}
