import { describe, expect, it } from "vitest";
import { ChristmasTown } from "../src/christmasTown.js";
import { distribute } from "../src/distribution.js";
import { ForecastOptimizer } from "../src/forecastOptimizer.js";

describe("distribution", () => {
  it("everyone is served when the reservoir is full", () => {
    const night = distribute(10_000, [
      { consumer: "HOMES", requestedLitres: 1_200, priority: "HIGH" },
      { consumer: "REPAIRS", requestedLitres: 500, priority: "NORMAL" },
      { consumer: "FACTORY", requestedLitres: 1_300, priority: "NORMAL" },
    ]);

    expect(night.delivered("HOMES")).toBe(1_200);
    expect(night.delivered("REPAIRS")).toBe(500);
    expect(night.delivered("FACTORY")).toBe(1_300);
    expect(night.remainingLitres).toBe(7_000);
  });

  it("higher priority is served first", () => {
    const night = distribute(4_000, [
      { consumer: "FACTORY", requestedLitres: 3_000, priority: "LOW" },
      { consumer: "HOMES", requestedLitres: 3_000, priority: "CRITICAL" },
    ]);

    expect(night.delivered("HOMES")).toBe(3_000);
    expect(night.delivered("FACTORY")).toBe(1_000);
  });

  it("a shortage is shared in proportion to the requests", () => {
    const night = distribute(3_000, [
      { consumer: "HOMES", requestedLitres: 2_000, priority: "NORMAL" },
      { consumer: "REPAIRS", requestedLitres: 4_000, priority: "NORMAL" },
    ]);

    expect(night.delivered("HOMES")).toBe(1_000);
    expect(night.delivered("REPAIRS")).toBe(2_000);
    expect(night.remainingLitres).toBe(0);
  });

  it("a litre that cannot be split stays in the reservoir", () => {
    const night = distribute(1, [
      { consumer: "HOMES", requestedLitres: 2, priority: "CRITICAL" },
      { consumer: "REPAIRS", requestedLitres: 2, priority: "CRITICAL" },
    ]);

    expect(night.totalDelivered + night.remainingLitres).toBe(1);
  });

  it("homes get a margin on cold nights", () => {
    const town = new ChristmasTown(new ForecastOptimizer());

    const night = town.night({
      reservoirLitres: 20_000,
      readings: [
        { consumer: "HOMES", litres: 1_000 },
        { consumer: "REPAIRS", litres: 400 },
      ],
    });

    expect(night.delivered("HOMES")).toBe(1_100);
    expect(night.delivered("REPAIRS")).toBe(400);
  });
});
