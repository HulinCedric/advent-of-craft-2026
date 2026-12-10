export class Destination {
  static readonly NEAR_FOR_DELIVERIES_LIMIT_KM = 500;

  readonly city: string;
  readonly distanceKm: number;
  readonly crossesSea: boolean;
  readonly crossesOcean: boolean;

  constructor(city: string, distanceKm: number, crossesSea: boolean, crossesOcean: boolean) {
    this.city = city;
    this.distanceKm = distanceKm;
    this.crossesSea = crossesSea;
    this.crossesOcean = crossesOcean;
  }

  get isNearForDeliveries(): boolean {
    return this.distanceKm <= Destination.NEAR_FOR_DELIVERIES_LIMIT_KM;
  }

  get crossesWater(): boolean {
    return this.crossesSea || this.crossesOcean;
  }

  isNear(): boolean {
    return this.distanceKm < 500;
  }
}
