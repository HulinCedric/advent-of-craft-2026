import { describe, expect, it } from "vitest";
import { Settings } from "../src/registry/settings.js";
import { StationRegistry } from "../src/registry/station-registry.js";
import { STATIONS } from "../src/station.js";

describe("registry", () => {
  it("every station has a profile", () => {
    const registry = StationRegistry.load();
    for (const station of STATIONS) {
      expect(registry.profile(station), station).toBeDefined();
    }
  });

  it("stations are found by telegraph code", () => {
    expect(StationRegistry.load().byCode("RE")).toBe("RESERVOIR");
  });

  it("settings are read from the resources", () => {
    expect(Settings.load().flag("telegraph.enabled")).toBe(false);
  });
});
