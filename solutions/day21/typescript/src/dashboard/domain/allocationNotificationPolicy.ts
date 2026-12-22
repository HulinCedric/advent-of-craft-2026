export interface ZoneSupply {
  zone: string;
  litres: number;
  priority: string;
}

export interface Notification {
  zone: string;
  litres: number;
  priority: string;
}

export class AllocationNotificationPolicy {
  forAllocations(supplies: readonly ZoneSupply[]): Notification[] {
    return supplies.map((supply) => ({ ...supply }));
  }
}
