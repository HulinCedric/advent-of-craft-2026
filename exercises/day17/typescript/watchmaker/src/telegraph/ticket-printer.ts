import type { Ticket } from "./ticket.js";

export class TicketPrinter {
  private readonly punched: string[] = [];

  print(ticket: Ticket): void {
    this.punched.push(ticket.punch());
  }

  tape(): string[] {
    return [...this.punched];
  }
}
