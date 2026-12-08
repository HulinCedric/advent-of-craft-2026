export class Destination {
  private city: string;
  private distanceKm: number;
  private crossesSea: boolean;
  private crossesOcean: boolean;

  constructor(city: string, distanceKm: number, crossesSea: boolean, crossesOcean: boolean) {
    this.city = city;
    this.distanceKm = distanceKm;
    this.crossesSea = crossesSea;
    this.crossesOcean = crossesOcean;
  }

  getCity(): string {
    return this.city;
  }

  setCity(city: string): void {
    this.city = city;
  }

  getDistanceKm(): number {
    return this.distanceKm;
  }

  setDistanceKm(distanceKm: number): void {
    this.distanceKm = distanceKm;
  }

  isCrossesSea(): boolean {
    return this.crossesSea;
  }

  setCrossesSea(crossesSea: boolean): void {
    this.crossesSea = crossesSea;
  }

  isCrossesOcean(): boolean {
    return this.crossesOcean;
  }

  setCrossesOcean(crossesOcean: boolean): void {
    this.crossesOcean = crossesOcean;
  }

  isNear(): boolean {
    return this.distanceKm < 500;
  }

  equals(other: unknown): boolean {
    if (this === other) return true;
    if (!(other instanceof Destination)) return false;
    return this.distanceKm === other.distanceKm && this.crossesSea === other.crossesSea
      && this.crossesOcean === other.crossesOcean && this.city === other.city;
  }
}
