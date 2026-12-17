import type { Pay } from "./pay";

export type Payout = { readonly paid: Pay } | { readonly refused: string };

export const paid = (pay: Pay): Payout => ({ paid: pay });

export const refused = (reason: string): Payout => ({ refused: reason });
