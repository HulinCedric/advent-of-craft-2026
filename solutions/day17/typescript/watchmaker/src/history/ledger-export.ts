import type { Alarm } from "./alarm.js";

export function stamp(at: Date | undefined): string {
  return at === undefined ? "" : at.toISOString().replace(".000Z", "Z");
}

export function writeLedger(ledger: Alarm[], out: (line: string) => void): void {
  out("station,opened,level,red_since,signed,signed_until,closed");
  for (const alarm of ledger) {
    out([
      alarm.station,
      stamp(alarm.openedAt),
      alarm.level,
      stamp(alarm.redSince),
      stamp(alarm.signature?.at),
      stamp(alarm.signature?.until),
      stamp(alarm.closedAt),
    ].join(","));
  }
}
