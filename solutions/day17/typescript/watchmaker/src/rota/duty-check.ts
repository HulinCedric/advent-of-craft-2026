import { stamp } from "../history/ledger-export.js";
import type { Rota } from "./rota.js";

export class DutyCheck {
  private readonly notes: string[] = [];

  constructor(private readonly rota: Rota) {}

  signedIn(at: Date, clerk: string): void {
    const planned = this.rota.plannedAt(at);
    if (planned !== undefined && planned !== clerk) {
      this.notes.push(`${stamp(at)} ${clerk} took the desk, rota says ${planned}`);
    }
  }

  leftDesk(at: Date): void {
    const planned = this.rota.plannedAt(at);
    if (planned !== undefined) this.notes.push(`${stamp(at)} desk empty, rota says ${planned}`);
  }

  remarks(): string[] {
    return [...this.notes];
  }
}
