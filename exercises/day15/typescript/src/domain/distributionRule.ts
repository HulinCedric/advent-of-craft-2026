import type { WaterAllocation, WaterZone } from "./waterZone";

export class DistributionRule {
  static plan(zones: readonly WaterZone[], availableLitres: number): WaterAllocation[] {
    let remainingLitres = availableLitres;
    const allocations: WaterAllocation[] = [];

    for (const zone of zones) {
      if (remainingLitres <= 0) {
        break;
      }

      const litres = Math.min(zone.requestedLitres, remainingLitres);
      if (litres <= 0) {
        continue;
      }

      allocations.push({
        zoneId: zone.id,
        zoneName: zone.name,
        litres,
        priority: zone.priority,
      });
      remainingLitres -= litres;
    }

    return allocations;
  }
}
