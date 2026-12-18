export class Roster {
  private name?: string;

  handOverTo(name: string): void {
    this.name = name;
  }

  standDown(): void {
    this.name = undefined;
  }

  clerk(): string | undefined {
    return this.name;
  }

  deskEmpty(): boolean {
    return this.name === undefined;
  }
}
