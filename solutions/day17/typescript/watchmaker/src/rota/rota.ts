import { resource } from "../registry/resources.js";
import { RotaLine } from "./rota-line.js";

const CLOCK = /^\d{2}:\d{2}(:\d{2})?$/;

function clock(value: string): string {
  if (!CLOCK.test(value)) throw new Error(`Expected HH:mm, got ${value}`);
  return value.length === 5 ? `${value}:00` : value;
}

export class Rota {
  private constructor(private readonly lines: readonly RotaLine[]) {}

  static load(name: string): Rota {
    const text = resource(name);
    if (text === undefined) return new Rota([]);
    const lines = text.split(/\r?\n/)
      .filter((line) => line.trim() && !line.startsWith("#"))
      .map((line) => line.trim().split(/\s+/))
      .map(([from, to, clerk]) => new RotaLine(clock(from), clock(to), clerk));
    return new Rota(lines);
  }

  plannedAt(at: Date): string | undefined {
    const time = at.toISOString().slice(11, 19);
    return this.lines.find((line) => line.covers(time))?.clerk;
  }
}
