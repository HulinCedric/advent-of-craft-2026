import { describe, expect, it } from "vitest";
import { LegacyLogFormat } from "../src/archive/legacy-log-format.js";
import { Report } from "../src/archive/report.js";
import { StationRegistry } from "../src/registry/station-registry.js";

const format = new LegacyLogFormat(StationRegistry.load(), 19);

describe("legacy log format", () => {
  it("a notebook page becomes a report", () => {
    const page = ["13/12/98 03:06:33 IN Fig", "13/12/98 03:06:38 RE-T", "13/12/98 03:07:13 SIG RE"];
    expect(format.convert(page, "RESERVOIR", "03:08:00")).toBe(
      "1998-12-13 | RESERVOIR | 03:06:33 SHIFT Fig, 03:06:38 TRIP RESERVOIR, 03:07:13 ACK RESERVOIR | 03:08:00");
  });

  it("a converted page can be replayed", () => {
    const page = ["04/12/99 00:10:31 IN Plum", "04/12/99 00:10:41 SL-T"];
    expect(Report.parse(format.convert(page, "SLEIGH", "00:11:00")).replay()).toBe("RED@Plum");
  });

  it("unknown codes are refused", () => {
    expect(() => format.convert(["04/12/99 00:10:41 XX-T"], "SLEIGH", "00:11:00")).toThrow();
  });
});
