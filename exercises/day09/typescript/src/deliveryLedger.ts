import { Gift } from "./gift.ts";

export class DeliveryLedger {
  private night: Date;
  private entries: string[] = [];

  constructor(night: Date) {
    this.night = night;
  }

  record(gift: Gift, code: string | null): void {
    if (code == null) {
      return;
    }
    this.entries.push(this.formatNight() + ";" + gift.getId() + ";" + code);
  }

  lines(): readonly string[] {
    return [...this.entries];
  }

  findLastCode(giftId: string): string | null {
    let last: string | null = null;
    for (const line of this.entries) {
      const parts = line.split(";");
      if (parts[1] === giftId) {
        last = parts[2];
      }
    }
    return last;
  }

  countByCode(): Map<string, number> {
    const counts = new Map<string, number>();
    for (const line of this.entries) {
      const code = line.split(";")[2];
      if (counts.has(code)) {
        counts.set(code, counts.get(code)! + 1);
      } else {
        counts.set(code, 1);
      }
    }
    return new Map([...counts.entries()].sort(([a], [b]) => (a < b ? -1 : a > b ? 1 : 0)));
  }

  private formatNight(): string {
    const month = String(this.night.getMonth() + 1).padStart(2, "0");
    const day = String(this.night.getDate()).padStart(2, "0");
    return this.night.getFullYear() + "-" + month + "-" + day;
  }
}
