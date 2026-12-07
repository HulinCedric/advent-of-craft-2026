import type { Elf, Workshop } from "./roster.js";
import type { Tank } from "./tank.js";

const CRAFTSPERSON_BASE_TENTHS = 30;
const APPRENTICE_BASE_TENTHS = 20;
const NIGHT_SHIFT_FACTOR = 1.5;
const LOW_STOCK_PERCENT = 30;
const SURVIVAL_FLOOR_TENTHS = 15;

export function dailyRationLitres(elf: Elf, workshop: Workshop, tank: Tank): number {
  let rationTenths = baseRationTenths(elf);
  if (!isExemptFromCuts(workshop)) {
    rationTenths = reducedForLowStock(rationTenths, tank);
  }
  return Math.max(SURVIVAL_FLOOR_TENTHS, rationTenths) / 10;
}

function baseRationTenths(elf: Elf): number {
  const base = elf.role === "APPRENTICE" ? APPRENTICE_BASE_TENTHS : CRAFTSPERSON_BASE_TENTHS;
  return elf.shift === "NIGHT" ? base * NIGHT_SHIFT_FACTOR : base;
}

function isExemptFromCuts(workshop: Workshop): boolean {
  return workshop.kind === "FORGE";
}

function reducedForLowStock(rationTenths: number, tank: Tank): number {
  const thresholdTenths = tank.tenthsAt(LOW_STOCK_PERCENT);
  const stockTenths = tank.stockLitres * 10;
  if (stockTenths >= thresholdTenths) return rationTenths;
  return Math.floor(rationTenths * stockTenths / thresholdTenths);
}
