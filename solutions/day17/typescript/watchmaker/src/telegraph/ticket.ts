export class Ticket {
  constructor(readonly line: string, readonly code: string, readonly level: string, readonly at: Date) {}

  punch(): string {
    return `${this.line}/${this.code}/${this.level[0]}/${Math.floor(this.at.getTime() / 1000)}`;
  }
}
