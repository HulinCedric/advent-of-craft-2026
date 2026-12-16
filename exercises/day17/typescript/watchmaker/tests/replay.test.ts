import { describe, expect, it } from "vitest";
import { Report } from "../src/archive/report.js";

const pumps = (events: string, time: string) =>
  Report.parse(`2026-12-01 | PUMPS | 03:00:00 SHIFT Ivy, ${events} | ${time}`).replay();

describe("replay", () => {
  it("operator sees the station on the board", () => {
    expect(pumps("03:04:00 TRIP PUMPS", "03:05:00")).toBe("RED@Ivy");
  });

  it("morning log at the pump house", () => {
    expect(pumps("03:01:00 WATCH PUMPS, 03:01:12 WATCH PUMPS", "03:02:00")).toBe("YELLOW@Ivy");
  });

  it("report is repeatable", () => {
    const entry = Report.parse("2003-11-18 | MILL | 03:01:11 SHIFT Kit, 03:04:00 TRIP MILL | 03:10:00");
    expect(entry.replay()).toBe("RED@Kit");
    expect(entry.replay()).toBe("RED@Kit");
  });

  it("can look at a single station", () => {
    expect(pumps("03:04:00 TRIP MILL", "03:05:00")).toBe("DARK");
  });

  it("events after the snapshot are rejected", () => {
    expect(() => pumps("03:04:00 TRIP MILL", "03:03:59")).toThrow();
  });

  it("events cannot go backwards", () => {
    expect(() => pumps("03:04:00 TRIP MILL, 03:01:00 ACK MILL", "03:05:00")).toThrow();
  });
});
