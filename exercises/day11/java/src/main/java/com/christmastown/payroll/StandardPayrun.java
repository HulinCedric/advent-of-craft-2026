package com.christmastown.payroll;

/** Regular weekly run for the day-shift elves. */
public class StandardPayrun implements Payrun {

    private final PayCalculator calculator = new PayCalculator();

    @Override
    public Pay pay(Elf elf, Week week) {
        return calculator.computePay(elf, week, false, false, false);
    }
}
