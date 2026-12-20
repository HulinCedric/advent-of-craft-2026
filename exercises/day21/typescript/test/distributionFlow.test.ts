import { DatabaseSync } from "node:sqlite";
import { afterEach, beforeEach, describe, expect, it } from "vitest";
import { DistributeWaterService } from "../src/application/distributeWaterService";
import { initializeSchema } from "../src/infrastructure/initializeSchema";
import { SqlZoneRepository } from "../src/infrastructure/secondary/sqlZoneRepository";
import type { DashboardNotifier } from "../src/application/ports/dashboardNotifier";
import type { ValveController } from "../src/application/ports/valveController";
import type { WaterAllocation } from "../src/domain/waterZone";
import { ConsoleDashboardNotifier } from "../src/infrastructure/secondary/consoleDashboardNotifier";

describe("distribution flow", () => {
  let database: DatabaseSync;

  beforeEach(() => {
    database = new DatabaseSync(":memory:");
    initializeSchema(database);
    database.prepare(`
      INSERT INTO zones (id, name, requested_litres, priority)
      VALUES (?, ?, ?, ?)
    `).run("decorations", "Atelier de décorations", 40, 0);
    database.prepare(`
      INSERT INTO zones (id, name, requested_litres, priority)
      VALUES (?, ?, ?, ?)
    `).run("network-repair", "Atelier de réparation du réseau", 20, 1);
  });

  afterEach(() => database.close());

  it("allocates water and notifies the dashboard", () => {
    const valves = new RecordingValveController();
    const dashboard = new RecordingDashboardNotifier();
    const useCase = new DistributeWaterService(
      new SqlZoneRepository(database),
      valves,
      dashboard,
    );

    const allocations = useCase.execute({ availableLitres: 30 });

    expect(allocations).toEqual([
      {
        zoneId: "network-repair",
        zoneName: "Atelier de réparation du réseau",
        litres: 20,
        priority: 1,
      },
      {
        zoneId: "decorations",
        zoneName: "Atelier de décorations",
        litres: 10,
        priority: 0,
      },
    ]);
    expect(valves.applied).toEqual(allocations);
    expect(dashboard.notified).toEqual(allocations);
    expect(database.prepare("SELECT COUNT(*) AS count FROM allocations").get()?.count).toBe(2);
  });

  it("formats the dashboard notification", () => {
    const lines: string[] = [];
    const notifier = new ConsoleDashboardNotifier((line) => lines.push(line));

    notifier.notifyDashboard([
      {
        zoneId: "network-repair",
        zoneName: "Atelier de réparation du réseau",
        litres: 20,
        priority: 1,
      },
      {
        zoneId: "decorations",
        zoneName: "Atelier de décorations",
        litres: 10,
        priority: 0,
      },
    ]);

    expect(lines).toEqual([
      "Tableau de bord : Atelier de réparation du réseau, 20 L (RepairWorkshop)",
      "Tableau de bord : Atelier de décorations, 10 L (NonEssential)",
    ]);
  });
});

class RecordingValveController implements ValveController {
  applied: readonly WaterAllocation[] = [];

  apply(allocations: readonly WaterAllocation[]): void {
    this.applied = [...allocations];
  }
}

class RecordingDashboardNotifier implements DashboardNotifier {
  notified: readonly WaterAllocation[] = [];

  notifyDashboard(allocations: readonly WaterAllocation[]): void {
    this.notified = [...allocations];
  }
}
