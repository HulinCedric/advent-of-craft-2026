import type { StationRegistry } from "../registry/station-registry.js";

const NOTEBOOK = /^(\d{2})\/(\d{2})\/(\d{2})$/;
const WIRE: Record<string, string> = { W: "WATCH", T: "TRIP", C: "CLEAR" };

export class LegacyLogFormat {
  constructor(private readonly registry: StationRegistry, private readonly century: number) {}

  convert(notebook: string[], station: string, observation: string): string {
    let day: string | undefined;
    const events: string[] = [];
    for (const line of notebook) {
      const cells = line.trim().split(/\s+/);
      if (cells.length < 3) throw new Error(`Unreadable notebook line: ${line}`);
      day = this.date(cells[0]);
      events.push(`${cells[1]} ${this.command(cells[2], cells[3] ?? "")}`);
    }
    if (day === undefined) throw new Error("Empty notebook page");
    return `${day} | ${station} | ${events.join(", ")} | ${observation}`;
  }

  private date(cell: string): string {
    const match = NOTEBOOK.exec(cell);
    if (!match) throw new Error(`Expected dd/MM/yy, got ${cell}`);
    const [day, month, yy] = match.slice(1).map(Number);
    const parsed = new Date(Date.UTC(2000 + yy, month - 1, day));
    if (parsed.getUTCMonth() !== month - 1 || parsed.getUTCDate() !== day) throw new Error(`No such day ${cell}`);
    const year = this.century * 100 + yy;
    const lastDay = new Date(Date.UTC(year, month, 0)).getUTCDate();
    const pad = (value: number, width = 2) => String(value).padStart(width, "0");
    return `${pad(year, 4)}-${pad(month)}-${pad(Math.min(day, lastDay))}`;
  }

  private command(code: string, operand: string): string {
    switch (code) {
      case "IN": return `SHIFT ${operand}`;
      case "OUT": return "OFF";
      case "SIG": return `ACK ${this.station(operand)}`;
      case "PERMIT": return `WORK ${this.station(operand)}`;
      case "DONE": return `END ${this.station(operand)}`;
      default: return this.wire(code);
    }
  }

  private wire(code: string): string {
    const parts = code.split("-");
    if (parts.length !== 2) throw new Error(`Unknown notebook code ${code}`);
    const kind = WIRE[parts[1]];
    if (kind === undefined) throw new Error(`Unknown signal ${parts[1]}`);
    return `${kind} ${this.station(parts[0])}`;
  }

  private station(code: string): string {
    const station = this.registry.byCode(code);
    if (station === undefined) throw new Error(`Unknown station code ${code}`);
    return station;
  }
}
