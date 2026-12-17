import assert from "node:assert/strict";
import { defineParameterType, Given, Then, When } from "@cucumber/cucumber";
import type { Elf } from "../src/elf";
import { NightShiftPayrun } from "../src/nightShiftPayrun";
import { OvertimePayrun } from "../src/overtimePayrun";
import type { Pay } from "../src/pay";
import type { Payout } from "../src/payout";
import type { Payrun } from "../src/payrun";
import { PeakSeasonPayrun } from "../src/peakSeasonPayrun";
import { StandardPayrun } from "../src/standardPayrun";
import { Week } from "../src/week";

const CHRISTMAS_WEEK = Week.starting(2026, 12, 21);
const ORDINARY_WEEK = Week.starting(2026, 12, 7);

defineParameterType({
  name: "payrun",
  regexp: /standard|night shift|peak season|overtime/,
  transformer: (name: string): Payrun => {
    switch (name) {
      case "standard":
        return new StandardPayrun();
      case "night shift":
        return new NightShiftPayrun();
      case "peak season":
        return new PeakSeasonPayrun();
      default:
        return new OvertimePayrun();
    }
  },
});

interface PayrollWorld {
  rate: number;
  loggedHours: number;
  restHours?: number;
  worksNights: boolean;
  onCall?: boolean;
  payout: Payout;
}

Given("a day elf paid {float} an hour who logged {float} hours", function (this: PayrollWorld, rate: number, loggedHours: number) {
  Object.assign(this, { rate, loggedHours, worksNights: false });
});

Given("a night elf paid {float} an hour who logged {float} hours", function (this: PayrollWorld, rate: number, loggedHours: number) {
  Object.assign(this, { rate, loggedHours, worksNights: true });
});

Given("the elf is on call", function (this: PayrollWorld) {
  this.onCall = true;
});

Given("the elf had {float} hours of rest", function (this: PayrollWorld, restHours: number) {
  this.restHours = restHours;
});

When("the {payrun} run pays the elf for Christmas week", function (this: PayrollWorld, payrun: Payrun) {
  payFor(this, payrun, CHRISTMAS_WEEK);
});

When("the {payrun} run pays the elf for an ordinary week", function (this: PayrollWorld, payrun: Payrun) {
  payFor(this, payrun, ORDINARY_WEEK);
});

Then("the elf is paid {float}", function (this: PayrollWorld, amount: number) {
  shouldBePaid(this.payout, amount);
});

Then("the elf is paid {float} on call", function (this: PayrollWorld, amount: number) {
  assert.equal(shouldBePaid(this.payout, amount).kind, "ON-CALL");
});

Then("the run refuses the elf for lack of night rest", function (this: PayrollWorld) {
  assert.deepEqual(this.payout, { refused: "Not enough night rest for e99" });
});

Then("the elf is refused under Article 1", function (this: PayrollWorld) {
  assert.deepEqual(this.payout, { refused: "Not enough rest for e99" });
});

function payFor(world: PayrollWorld, payrun: Payrun, week: Week): void {
  const elf: Elf = {
    id: "e99",
    name: "Sprig",
    baseRate: world.rate,
    loggedHours: world.loggedHours,
    restHours: world.restHours ?? 12,
    worksNights: world.worksNights,
    onCall: world.onCall ?? false,
  };
  world.payout = payrun.payoutFor(elf, week);
}

function shouldBePaid(payout: Payout, amount: number): Pay {
  assert.ok("paid" in payout, `expected a pay, got ${JSON.stringify(payout)}`);
  assert.ok(Math.abs(payout.paid.amount - amount) < 0.001, `expected ${amount}, got ${payout.paid.amount}`);
  return payout.paid;
}
