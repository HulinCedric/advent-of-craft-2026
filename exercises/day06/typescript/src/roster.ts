import { readFileSync } from "node:fs";

export interface Elf {
  name: string;
  workshop: string;
  role: "CRAFTSPERSON" | "APPRENTICE";
  shift: "DAY" | "NIGHT";
}

export interface Workshop {
  name: string;
  kind: "ASSEMBLY" | "FORGE" | "PACKING";
  capacityLitres: number;
}

function rows(file: string): string[][] {
  return readFileSync(`data/${file}`, "utf8").trimEnd().split(/\r?\n/).slice(1)
    .map(line => line.split(","));
}

export function loadRoster() {
  const elves: Elf[] = rows("elves.csv").map(([name, workshop, role, shift]) => ({
    name, workshop, role: role as Elf["role"], shift: shift as Elf["shift"],
  }));
  const workshops: Workshop[] = rows("workshops.csv").map(([name, kind, capacity]) => ({
    name, kind: kind as Workshop["kind"], capacityLitres: Number(capacity),
  }));
  return { elves, workshops };
}
