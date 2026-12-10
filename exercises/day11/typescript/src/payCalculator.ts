import type { Elf } from "./elf";
import type { Pay } from "./pay";
import type { Week } from "./week";
import { WorkCalendar } from "./workCalendar";

const WEEKLY_CAP = 48;

export class PayCalculator {
  computePay(e: Elf, w: Week, overtime: boolean, nightShift: boolean, seasonal: boolean): Pay {
    this.checkContract(e);
    if (!overtime) {
      this.checkWeeklyCap(e);
    }
    const cal = overtime
      ? WorkCalendar.workshop()
      : seasonal
        ? WorkCalendar.peak()
        : WorkCalendar.standard();
    const hours = cal.hoursWorked(e);
    let rate = e.baseRate;
    if (overtime) {
      rate *= nightShift ? 2.0 : 1.5;
    }
    if (seasonal && !overtime) {
      rate *= 1.1;
    }
    if (nightShift && !overtime) {
      rate += 0.8;
    }
    return { elfId: e.id, week: w, amount: this.round(hours * rate), kind: overtime ? "OT" : "REG" };
  }

  private checkContract(e: Elf): void {
    if (e.baseRate <= 0) {
      throw new Error(`No valid contract for ${e.id}`);
    }
  }

  private checkWeeklyCap(e: Elf): void {
    if (e.loggedHours > WEEKLY_CAP) {
      throw new Error(`Timesheet above weekly cap for ${e.id}`);
    }
  }

  private round(amount: number): number {
    return Math.round(amount * 100.0) / 100.0;
  }
}
