package com.christmastown.payroll;

/** Weekly run during the peak season (November and December). */
public class PeakSeasonPayrun implements Payrun {

    private static final double HOURS_PER_WEEK = 48;
    private static final double SEASONAL_BONUS = 1.1;
    private static final double NIGHT_DIFFERENTIAL = 0.8;

    @Override
    public Payout payoutFor(Elf elf, Week week) {
        return RegularRun.payoutFor(elf, week, PeakSeasonPayrun::regularPay);
    }

    private static Pay regularPay(Elf elf, Week week) {
        double hours = Math.min(elf.loggedHours(), HOURS_PER_WEEK);
        double rate = elf.baseRate() * SEASONAL_BONUS;
        if (elf.worksNights()) {
            rate += NIGHT_DIFFERENTIAL;
        }
        double amount = hours * rate + ChristmasSupplement.forHours(hours, week);
        return new Pay(elf.id(), week, amount, "REG");
    }
}
