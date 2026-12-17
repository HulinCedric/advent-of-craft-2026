package com.christmastown.payroll;

public interface Payrun {

    Payout payoutFor(Elf elf, Week week);
}
