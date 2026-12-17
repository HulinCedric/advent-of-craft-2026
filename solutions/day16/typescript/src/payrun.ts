import type { Elf } from "./elf";
import type { Payout } from "./payout";
import type { Week } from "./week";

export interface Payrun {
  payoutFor(elf: Elf, week: Week): Payout;
}
