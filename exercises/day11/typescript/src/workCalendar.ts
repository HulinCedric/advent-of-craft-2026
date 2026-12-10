import type { Elf } from "./elf";

export class WorkCalendar {
  private constructor(private readonly weeklyLimit: number) {}

  static standard(): WorkCalendar {
    return new WorkCalendar(40);
  }

  static peak(): WorkCalendar {
    return new WorkCalendar(48);
  }

  static workshop(): WorkCalendar {
    return new WorkCalendar(Number.MAX_VALUE);
  }

  hoursWorked(elf: Elf): number {
    return Math.min(elf.loggedHours, this.weeklyLimit);
  }
}
