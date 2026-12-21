export type Need = "ESSENTIAL" | "DISCRETIONARY";

export const CONSUMERS = ["HOMES", "REPAIRS", "FACTORY", "AI_COOLING"] as const;

export type Consumer = (typeof CONSUMERS)[number];

const details: Record<Consumer, { label: string; need: Need }> = {
  HOMES: { label: "Homes", need: "ESSENTIAL" },
  REPAIRS: { label: "Repair workshop", need: "ESSENTIAL" },
  FACTORY: { label: "Toy factory", need: "DISCRETIONARY" },
  AI_COOLING: { label: "AI cooling", need: "DISCRETIONARY" },
};

export function labelOf(consumer: Consumer): string {
  return details[consumer].label;
}

export function needOf(consumer: Consumer): Need {
  return details[consumer].need;
}
