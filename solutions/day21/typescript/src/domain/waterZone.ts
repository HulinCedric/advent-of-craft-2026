export enum ZonePriority {
  NonEssential = 0,
  RepairWorkshop = 1,
}

export interface WaterZone {
  id: string;
  name: string;
  requestedLitres: number;
  priority: ZonePriority;
}

export interface WaterAllocation {
  zoneId: string;
  zoneName: string;
  litres: number;
  priority: ZonePriority;
}
