package com.christmastown.payroll;

/** Weekly run for the elves working nights. */
public class NightShiftPayrun implements Payrun {

    private static final double HOURS_PER_WEEK = 40;
    private static final double NIGHT_DIFFERENTIAL = 0.8;

    @Override
    public Payout payoutFor(Elf elf, Week week) {
        return RegularRun.payoutFor(elf, week, NightShiftPayrun::regularPay);
    }

    private static Pay regularPay(Elf elf, Week week) {
        double hours = Math.min(elf.loggedHours(), HOURS_PER_WEEK);
        double rate = elf.baseRate() + NIGHT_DIFFERENTIAL;
        double amount = hours * rate + ChristmasSupplement.forHours(hours, week);
        return new Pay(elf.id(), week, amount, "REG");
    }
}
