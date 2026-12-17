package com.christmastown.payroll;

/** Pays the timesheets that the regular runs refuse because they are above the weekly cap. */
public class OvertimePayrun implements Payrun {

    private static final double DAY_MULTIPLIER = 1.5;
    private static final double NIGHT_MULTIPLIER = 2.0;

    @Override
    public Payout payoutFor(Elf elf, Week week) {
        return EveryRun.payoutFor(elf, week)
                .orElseGet(() -> new Payout.Paid(overtimePay(elf, week)));
    }

    private static Pay overtimePay(Elf elf, Week week) {
        double rate = elf.baseRate() * (elf.worksNights() ? NIGHT_MULTIPLIER : DAY_MULTIPLIER);
        return new Pay(elf.id(), week, elf.loggedHours() * rate, "OT");
    }
}
