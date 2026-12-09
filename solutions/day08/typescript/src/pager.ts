import type { Alert } from "./alert";

export interface Pager {
  send(apiKey: string, alert: Alert): Promise<void>;
}
