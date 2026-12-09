import type { Alert } from "./alert";
import { type Elf, isOnNightShift } from "./elf";
import type { Pager } from "./pager";
import type { ReadingStore } from "./readingStore";

export type Clock = () => Date;

export const LOW_WATER_LEVEL = 12;
export const PAGER_GAP_MILLIS = 200;

/**
 * Pages the elves on night shift when the water level of a zone drops.
 */
export class LeakAlerts {
  constructor(
    private readonly readings: ReadingStore,
    private readonly pager: Pager,
    private readonly pagerApiKey: string,
    private readonly clock: Clock,
  ) {}

  async alertsFor(zone: string, elves: Elf[]): Promise<Alert[]> {
    const low = this.readings.allReadings().filter((r) => r.zone === zone && r.level < LOW_WATER_LEVEL);
    if (low.length === 0) {
      return [];
    }
    return this.pageTheNightShift(elves, Math.min(...low.map((r) => r.level)));
  }

  private async pageTheNightShift(elves: Elf[], level: number): Promise<Alert[]> {
    const paged: Alert[] = [];
    for (const elf of elves.filter(isOnNightShift)) {
      const alert: Alert = { elf: elf.name, level, at: this.clock() };
      if (await this.tryToPage(alert)) {
        paged.push(alert);
      }
      await sleep(PAGER_GAP_MILLIS);
    }
    return paged;
  }

  nightCoverage(elves: Elf[]): number {
    return elves.filter(isOnNightShift).length;
  }

  private async tryToPage(alert: Alert): Promise<boolean> {
    try {
      await this.pager.send(this.pagerApiKey, alert);
      return true;
    } catch {
      return false;
    }
  }
}

function sleep(ms: number): Promise<void> {
  return new Promise((resolve) => setTimeout(resolve, ms));
}
