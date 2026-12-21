/** From the most urgent to the least. */
export const PRIORITIES = ["CRITICAL", "HIGH", "NORMAL", "LOW"] as const;

export type Priority = (typeof PRIORITIES)[number];
