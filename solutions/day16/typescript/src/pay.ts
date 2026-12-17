import type { Week } from "./week";

export interface Pay {
  readonly elfId: string;
  readonly week: Week;
  readonly amount: number;
  readonly kind: string;
}

export function pay(elfId: string, week: Week, amount: number, kind: string): Pay {
  return { elfId, week, amount: Math.round(amount * 100.0) / 100.0, kind };
}
