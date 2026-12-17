package com.christmastown.payroll;

/** Regular weekly run. */
public class StandardPayrun implements Payrun {

    private static final double HOURS_PER_WEEK = 40;

    @Override
    public Payout payoutFor(Elf elf, Week week) {
        return RegularRun.payoutFor(elf, week, StandardPayrun::regularPay);
    }

    private static Pay regularPay(Elf elf, Week week) {
        double hours = Math.min(elf.loggedHours(), HOURS_PER_WEEK);
        double amount = hours * elf.baseRate() + ChristmasSupplement.forHours(hours, week);
        return new Pay(elf.id(), week, amount, "REG");
    }
}
