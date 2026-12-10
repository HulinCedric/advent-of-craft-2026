package com.christmastown.payroll;

/** Pays the timesheets that the regular runs refuse because they are above the weekly cap. */
public class OvertimePayrun implements Payrun {

    private final PayCalculator calculator = new PayCalculator();

    @Override
    public Pay pay(Elf elf, Week week) {
        return calculator.computePay(elf, week, true, elf.worksNights(), false);
    }
}
