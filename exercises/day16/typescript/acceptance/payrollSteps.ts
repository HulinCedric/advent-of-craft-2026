import assert from "node:assert/strict";
import { Given, Then, When } from "@cucumber/cucumber";
import type { Elf } from "../src/elf";
import type { Pay } from "../src/pay";
import { StandardPayrun } from "../src/standardPayrun";
import { Week } from "../src/week";

const CHRISTMAS_WEEK = Week.starting(2026, 12, 21);

interface PayrollWorld {
  rate: number;
  loggedHours: number;
  onCall: boolean;
  pay: Pay;
}

Given("a day elf paid {float} an hour who logged {float} hours", function (this: PayrollWorld, rate: number, loggedHours: number) {
  this.rate = rate;
  this.loggedHours = loggedHours;
});

Given("the elf is on call", function (this: PayrollWorld) {
  this.onCall = true;
});

When("the standard run pays the elf for Christmas week", function (this: PayrollWorld) {
  const elf: Elf = {
    id: "e99",
    name: "Sprig",
    baseRate: this.rate,
    loggedHours: this.loggedHours,
    restHours: 12,
    worksNights: false,
    onCall: this.onCall ?? false,
  };
  this.pay = new StandardPayrun().pay(elf, CHRISTMAS_WEEK);
});

Then("the elf is paid {float} on call", function (this: PayrollWorld, amount: number) {
  assert.ok(Math.abs(this.pay.amount - amount) < 0.001, `expected ${amount}, got ${this.pay.amount}`);
  assert.equal(this.pay.kind, "ON-CALL");
});
