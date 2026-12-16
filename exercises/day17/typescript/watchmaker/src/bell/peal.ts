export class Peal {
  constructor(readonly tower: string, readonly pattern: string, readonly rounds: number) {}

  score(): string {
    return Array(this.rounds).fill(this.pattern).join(" ");
  }
}
