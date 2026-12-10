import { Destination } from "../src/destination.ts";
import { Gift } from "../src/gift.ts";

class GiftBuilder {
  private readonly isDigital: boolean;
  private weightInGrams = 1200;

  constructor(isDigital: boolean) {
    this.isDigital = isDigital;
  }

  weighing(grams: number): this {
    this.weightInGrams = grams;
    return this;
  }

  build(): Gift {
    return new Gift("G001", "Gift", this.weightInGrams, this.isDigital);
  }
}

class DestinationBuilder {
  private distanceKm = 120;
  private crossesSea = false;
  private crossesOcean = false;

  at(distanceKm: number): this {
    this.distanceKm = distanceKm;
    return this;
  }

  acrossTheSea(): this {
    this.crossesSea = true;
    return this;
  }

  acrossTheOcean(): this {
    this.crossesOcean = true;
    return this;
  }

  build(): Destination {
    return new Destination("City", this.distanceKm, this.crossesSea, this.crossesOcean);
  }
}

export const aParcel = () => new GiftBuilder(false);
export const aDigitalGift = () => new GiftBuilder(true);
export const aDestination = () => new DestinationBuilder();
