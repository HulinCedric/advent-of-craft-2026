export class Tank {
  constructor(readonly capacityLitres: number, readonly stockLitres: number) {
    if (stockLitres < 0) throw new RangeError(`stock must not be negative: ${stockLitres}`);
  }

  tenthsAt(percent: number): number {
    return this.capacityLitres * percent * 10 / 100;
  }
}
