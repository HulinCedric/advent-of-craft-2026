import { contractRefusalFor } from "./contract";
import type { Elf } from "./elf";
import { onCallPayoutFor } from "./onCallPay";
import type { Payout } from "./payout";
import type { Week } from "./week";

export function everyRunPayoutFor(elf: Elf, week: Week): Payout | undefined {
  return contractRefusalFor(elf)
    ?? onCallPayoutFor(elf, week);
}
