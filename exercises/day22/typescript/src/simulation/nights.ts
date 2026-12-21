import type { WaterNetwork } from "../waterNetwork.js";

export const WINTER_SEED = 2212n;

/** Winter nights in Christmas Town, the same ones every run and in every language of this exercise. */
export function tonight(): WaterNetwork {
  return {
    reservoirLitres: 10_000,
    readings: [
      { consumer: "HOMES", litres: 1_500 },
      { consumer: "REPAIRS", litres: 900 },
      { consumer: "FACTORY", litres: 1_300 },
      { consumer: "AI_COOLING", litres: 2_500 },
    ],
  };
}

export class Nights {
  private readonly random: JavaRandom;

  constructor(seed: bigint) {
    this.random = new JavaRandom(seed);
  }

  next(): WaterNetwork {
    return {
      reservoirLitres: this.between(500, 14_000),
      readings: [
        { consumer: "HOMES", litres: this.between(400, 2_200) },
        { consumer: "REPAIRS", litres: this.between(100, 1_200) },
        { consumer: "FACTORY", litres: this.between(300, 2_500) },
        { consumer: "AI_COOLING", litres: this.between(500, 3_000) },
      ],
    };
  }

  private between(min: number, max: number): number {
    return min + this.random.nextInt(max - min + 1);
  }
}

const MULTIPLIER = 0x5deece66dn;
const MASK = (1n << 48n) - 1n;
const INT_MAX = 0x7fffffff;

/** Same sequence as java.util.Random, so that every stack simulates the same winter. */
class JavaRandom {
  private state: bigint;

  constructor(seed: bigint) {
    this.state = (seed ^ MULTIPLIER) & MASK;
  }

  nextInt(bound: number): number {
    if ((bound & (bound - 1)) === 0) {
      return Number((BigInt(bound) * BigInt(this.nextBits())) >> 31n);
    }
    let bits: number;
    let value: number;
    do {
      bits = this.nextBits();
      value = bits % bound;
    } while (bits - value + (bound - 1) > INT_MAX);
    return value;
  }

  private nextBits(): number {
    this.state = (this.state * MULTIPLIER + 0xbn) & MASK;
    return Number(this.state >> 17n);
  }
}
