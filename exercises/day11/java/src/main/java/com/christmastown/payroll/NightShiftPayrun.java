package com.christmastown.payroll;

/** Weekly run for the elves working nights, outside the peak season. */
public class NightShiftPayrun implements Payrun {

    private final PayCalculator calculator = new PayCalculator();

    @Override
    public Pay pay(Elf elf, Week week) {
        return calculator.computePay(elf, week, false, true, false);
    }
}
