import type { Elf } from "./elf";
import type { Pay } from "./pay";
import { PayCalculator } from "./payCalculator";
import type { Payrun } from "./payrun";
import type { Week } from "./week";

/** Pays the timesheets that the regular runs refuse because they are above the weekly cap. */
export class OvertimePayrun implements Payrun {
  private readonly calculator = new PayCalculator();

  pay(elf: Elf, week: Week): Pay {
    return this.calculator.computePay(elf, week, true, elf.worksNights, false);
  }
}
