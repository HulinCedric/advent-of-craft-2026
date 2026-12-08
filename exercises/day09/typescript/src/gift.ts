export class Gift {
  private id: string;
  private name: string;
  private weightInGrams: number;
  private digital: boolean;

  constructor(id: string, name: string, weightInGrams: number, digital: boolean) {
    this.id = id;
    this.name = name;
    this.weightInGrams = weightInGrams;
    this.digital = digital;
  }

  getId(): string {
    return this.id;
  }

  setId(id: string): void {
    this.id = id;
  }

  getName(): string {
    return this.name;
  }

  setName(name: string): void {
    this.name = name;
  }

  getWeightInGrams(): number {
    return this.weightInGrams;
  }

  setWeightInGrams(weightInGrams: number): void {
    this.weightInGrams = weightInGrams;
  }

  isDigital(): boolean {
    return this.digital;
  }

  setDigital(digital: boolean): void {
    this.digital = digital;
  }

  equals(other: unknown): boolean {
    if (this === other) return true;
    if (!(other instanceof Gift)) return false;
    return this.weightInGrams === other.weightInGrams && this.digital === other.digital
      && this.id === other.id && this.name === other.name;
  }

  toString(): string {
    return "Gift{id='" + this.id + "', name='" + this.name + "', weightInGrams=" + this.weightInGrams + ", digital=" + this.digital + "}";
  }
}
