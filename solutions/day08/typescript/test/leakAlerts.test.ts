import { beforeEach, describe, expect, test } from "vitest";
import type { Alert } from "../src/alert";
import { LeakAlerts, PAGER_GAP_MILLIS } from "../src/leakAlerts";
import type { Pager } from "../src/pager";
import type { Reading } from "../src/reading";

const NOW = new Date("2026-12-01T03:00:00Z");

describe("LeakAlerts", () => {
  let paged: Alert[];
  let pagedAt: number[];
  let pager: Pager;

  beforeEach(() => {
    paged = [];
    pagedAt = [];
    pager = {
      send: async (_apiKey, alert) => {
        paged.push(alert);
        pagedAt.push(performance.now());
      },
    };
  });

  const serviceWith = (...readings: Reading[]) => serviceWithPager(pager, ...readings);
  const serviceWithPager = (p: Pager, ...readings: Reading[]) =>
    new LeakAlerts({ allReadings: () => readings }, p, "test-key", () => NOW);

  test("alerts the night elf when the level is low", async () => {
    const service = serviceWith({ zone: "north", level: 8 });

    const alerts = await service.alertsFor("north", [{ name: "Pip", shift: 3 }]);

    expect(alerts).toHaveLength(1);
    expect(alerts[0].elf).toBe("Pip");
    expect(alerts[0].level).toBe(8);
  });

  test("stays quiet when the level is fine", async () => {
    const service = serviceWith({ zone: "north", level: 20 });

    expect(await service.alertsFor("north", [{ name: "Pip", shift: 3 }])).toEqual([]);
  });

  test("does not page the day shift", async () => {
    const service = serviceWith({ zone: "north", level: 8 });

    expect(await service.alertsFor("north", [{ name: "Tilly", shift: 1 }])).toEqual([]);
  });

  test("ignores readings from other zones", async () => {
    const service = serviceWith({ zone: "south", level: 8 });

    expect(await service.alertsFor("north", [{ name: "Pip", shift: 4 }])).toEqual([]);
  });

  test("every alert is paged", async () => {
    const service = serviceWith({ zone: "north", level: 5 });

    const alerts = await service.alertsFor("north", [{ name: "Pip", shift: 3 }]);

    expect(paged).toEqual(alerts);
  });

  test("counts the elves on shifts three and four", () => {
    const service = serviceWith();

    const coverage = service.nightCoverage([
      { name: "Pip", shift: 3 },
      { name: "Wren", shift: 4 },
      { name: "Tilly", shift: 1 },
    ]);

    expect(coverage).toBe(2);
  });

  test("pages each night elf once for the zone, with the lowest level", async () => {
    const service = serviceWith({ zone: "north", level: 9 }, { zone: "north", level: 4 });

    await service.alertsFor("north", [{ name: "Pip", shift: 3 }]);

    expect(paged.map((a) => a.level)).toEqual([4]);
  });

  test("reads the sensors once whatever the number of elves", async () => {
    let reads = 0;
    const store = {
      allReadings: () => {
        reads++;
        return [{ zone: "north", level: 5 }];
      },
    };
    const service = new LeakAlerts(store, pager, "test-key", () => NOW);

    await service.alertsFor("north", [
      { name: "Pip", shift: 3 },
      { name: "Wren", shift: 4 },
      { name: "Bo", shift: 3 },
    ]);

    expect(reads).toBe(1);
  });

  test("stamps the alert with the clock time even when the pager is slow", async () => {
    const slowPager: Pager = { send: () => new Promise((resolve) => setTimeout(resolve, 200)) };
    const service = serviceWithPager(slowPager, { zone: "north", level: 5 });

    const [alert] = await service.alertsFor("north", [{ name: "Pip", shift: 3 }]);

    expect(alert.at).toEqual(NOW);
  });

  test("keeps paging the night shift when one pager fails", async () => {
    const pipsPagerIsAtTheRepairShop: Pager = {
      send: async (_apiKey, alert) => {
        if (alert.elf === "Pip") {
          throw new Error("pager offline");
        }
        paged.push(alert);
      },
    };
    const service = serviceWithPager(pipsPagerIsAtTheRepairShop, { zone: "north", level: 5 });

    const reported = await service.alertsFor("north", [
      { name: "Pip", shift: 3 },
      { name: "Wren", shift: 4 },
    ]);

    expect(paged.map((a) => a.elf)).toEqual(["Wren"]);
    expect(reported.map((a) => a.elf)).toEqual(["Wren"]);
  });

  test("leaves a gap between pages because the gateway drops fast messages", async () => {
    const service = serviceWith({ zone: "north", level: 5 });

    await service.alertsFor("north", [
      { name: "Pip", shift: 3 },
      { name: "Wren", shift: 4 },
    ]);

    expect(pagedAt[1] - pagedAt[0]).toBeGreaterThanOrEqual(PAGER_GAP_MILLIS - 10);
  });
});
