package com.christmastown.payroll;

/** Weekly run during the peak season (November and December). */
public class PeakSeasonPayrun implements Payrun {

    private final PayCalculator calculator = new PayCalculator();

    @Override
    public Pay pay(Elf elf, Week week) {
        return calculator.computePay(elf, week, false, elf.worksNights(), true);
    }
}
