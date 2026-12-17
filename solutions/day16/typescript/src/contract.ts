import type { Elf } from "./elf";
import { type Payout, refused } from "./payout";

export function contractRefusalFor(elf: Elf): Payout | undefined {
  return elf.baseRate <= 0 ? refused(`No valid contract for ${elf.id}`) : undefined;
}
