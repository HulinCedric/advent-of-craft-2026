export interface Elf {
  readonly name: string;
  readonly shift: number;
}

const NIGHT_SHIFTS: ReadonlySet<number> = new Set([3, 4]);

export const isOnNightShift = (elf: Elf): boolean => NIGHT_SHIFTS.has(elf.shift);
