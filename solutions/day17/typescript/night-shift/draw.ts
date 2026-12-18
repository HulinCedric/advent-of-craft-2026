import { existsSync, readFileSync, writeFileSync } from "node:fs";

const NIGHT: [shelf: string, count: number][] = [["ordinary", 2], ["combined", 1], ["boundary", 1], ["surprise", 1]];

class Shuffler {
  private static readonly MASK = (1n << 48n) - 1n;
  private seed: bigint;

  constructor(seed: bigint) {
    this.seed = (seed ^ 0x5deece66dn) & Shuffler.MASK;
  }

  private next(): number {
    this.seed = (this.seed * 0x5deece66dn + 0xbn) & Shuffler.MASK;
    return Number(this.seed >> 17n);
  }

  below(bound: number): number {
    if ((bound & -bound) === bound) return Number((BigInt(bound) * BigInt(this.next())) >> 31n);
    for (;;) {
      const bits = this.next();
      const value = bits % bound;
      if (bits - value + bound - 1 < 2 ** 31) return value;
    }
  }

  shuffle(items: string[]): void {
    for (let i = items.length; i > 1; i--) {
      const j = this.below(i);
      [items[i - 1], items[j]] = [items[j], items[i - 1]];
    }
  }
}

const args = process.argv.slice(2);
if (args.length > 1) throw new Error("Usage: npx tsx draw.ts [night number]");
const night = args.length === 0 ? BigInt(Math.floor(Math.random() * 1_000_000)) : BigInt(args[0]);
const file = `night-${night}.md`;
if (existsSync(file)) {
  console.log(`Night ${night} is already drawn. Read ${file}.`);
} else {
  const shuffler = new Shuffler(night);
  const page = [`# Night ${night}`, "",
    "Five nights from Alberon's cupboard, replayed on today's board. One at a time, in this order."];
  let number = 0;
  for (const [shelf, count] of NIGHT) {
    const reports = readFileSync(`archives/${shelf}.txt`, "utf8").split(/\r?\n/).filter((line) => line.trim());
    shuffler.shuffle(reports);
    for (const report of reports.slice(0, count)) {
      const board = report.lastIndexOf("|");
      page.push("", `## ${++number}`, "", `Logbook: \`${report.slice(0, board).trim()}\``,
        `Board: \`${report.slice(board + 1).trim()}\``);
    }
  }
  writeFileSync(file, page.join("\n") + "\n");
  console.log(`Night ${night}. Read ${file}.`);
}
