export type Command = (at: Date, operand: string) => void;

export class Switchboard {
  private readonly lines = new Map<string, Command>();

  on(name: string, command: Command): this {
    if (this.lines.has(name)) throw new Error(`Two commands named ${name}`);
    this.lines.set(name, command);
    return this;
  }

  route(at: Date, name: string, operand: string): void {
    const command = this.lines.get(name);
    if (command === undefined) throw new Error(`Unknown command ${name}, expected one of ${this.names().join(", ")}`);
    command(at, operand);
  }

  names(): string[] {
    return [...this.lines.keys()];
  }
}
