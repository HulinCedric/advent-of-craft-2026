import type { Consumer } from "./consumer.js";
import type { Priority } from "./priority.js";

export interface AllocationProposal {
  readonly consumer: Consumer;
  readonly requestedLitres: number;
  readonly priority: Priority;
}
