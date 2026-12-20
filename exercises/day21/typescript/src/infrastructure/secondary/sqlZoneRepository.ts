import type { DatabaseSync, SQLOutputValue } from "node:sqlite";
import type { ZoneRepository } from "../../application/ports/zoneRepository";
import { ZonePriority, type WaterAllocation, type WaterZone } from "../../domain/waterZone";

export class SqlZoneRepository implements ZoneRepository {
  constructor(private readonly database: DatabaseSync) {}

  listDemandingZones(): WaterZone[] {
    const rows = this.database.prepare(`
      SELECT id, name, requested_litres, priority
      FROM zones
      WHERE requested_litres > 0
      ORDER BY priority DESC
    `).all();

    return rows.map((row) => ({
      id: stringValue(row, "id"),
      name: stringValue(row, "name"),
      requestedLitres: integerValue(row, "requested_litres"),
      priority: priorityValue(integerValue(row, "priority")),
    }));
  }

  saveAllocations(allocations: readonly WaterAllocation[]): void {
    const insert = this.database.prepare(`
      INSERT INTO allocations (zone_id, zone_name, litres, priority)
      VALUES (?, ?, ?, ?)
    `);

    for (const allocation of allocations) {
      insert.run(
        allocation.zoneId,
        allocation.zoneName,
        allocation.litres,
        allocation.priority,
      );
    }
  }
}

function stringValue(row: Record<string, SQLOutputValue>, column: string): string {
  const value = row[column];
  if (typeof value !== "string") {
    throw new Error(`Expected ${column} to be text in the zones table.`);
  }
  return value;
}

function integerValue(row: Record<string, SQLOutputValue>, column: string): number {
  const value = row[column];
  if (typeof value !== "number" || !Number.isInteger(value)) {
    throw new Error(`Expected ${column} to be an integer in the zones table.`);
  }
  return value;
}

function priorityValue(value: number): ZonePriority {
  if (value === ZonePriority.NonEssential || value === ZonePriority.RepairWorkshop) {
    return value;
  }
  throw new Error(`Unknown zone priority: ${value}.`);
}
