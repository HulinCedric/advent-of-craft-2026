const CLOCK = /^([01]\d|2[0-3]):[0-5]\d:[0-5]\d$/;
const DAY = /^\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\d|3[01])$/;
const CLERK = /^[A-Z][a-z]+$/;

export function stamp(day: string, time: string): Date {
  if (!DAY.test(day)) throw new Error(`Expected a date like 2026-12-01, got ${day}`);
  if (!CLOCK.test(time)) throw new Error(`Expected HH:mm:ss, got ${time}`);
  const at = new Date(`${day}T${time}Z`);
  if (at.toISOString().slice(0, 10) !== day) throw new Error(`No such day ${day}`);
  return at;
}

export class Entry {
  constructor(readonly at: Date, readonly action: string, readonly subject: string) {}

  static parse(day: string, line: string): Entry {
    const parts = line.trim().split(/\s+/);
    if (parts.length < 2 || parts.length !== (parts[1] === "OFF" ? 2 : 3)) {
      throw new Error(`Expected a time, command and operand (OFF has no operand): ${line}`);
    }
    if (parts[1] === "SHIFT" && !CLERK.test(parts[2])) {
      throw new Error("Expected a clerk's name, e.g. Ivy");
    }
    return new Entry(stamp(day, parts[0]), parts[1], parts[2] ?? "");
  }
}
