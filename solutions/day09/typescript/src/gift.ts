export class Gift {
  static readonly CLASSIC_SLEIGH_WEIGHT_LIMIT_IN_GRAMS = 30_000;
  static readonly DRONE_WEIGHT_LIMIT_IN_GRAMS = 1_000;

  readonly id: string;
  readonly name: string;
  readonly weightInGrams: number;
  readonly isDigital: boolean;

  constructor(id: string, name: string, weightInGrams: number, isDigital: boolean) {
    this.id = id;
    this.name = name;
    this.weightInGrams = weightInGrams;
    this.isDigital = isDigital;
  }

  get fitsAClassicSleigh(): boolean {
    return this.weightInGrams <= Gift.CLASSIC_SLEIGH_WEIGHT_LIMIT_IN_GRAMS;
  }

  get fitsADrone(): boolean {
    return !this.isDigital && this.weightInGrams < Gift.DRONE_WEIGHT_LIMIT_IN_GRAMS;
  }
}
