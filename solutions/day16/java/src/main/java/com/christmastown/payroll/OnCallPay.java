package com.christmastown.payroll;

import java.util.Optional;

final class OnCallPay {

    private static final double MINIMUM_REST_HOURS = 11;
    private static final double DAY_MULTIPLIER = 2.0;
    private static final double NIGHT_MULTIPLIER = 3.0;

    static Optional<Payout> payoutFor(Elf elf, Week week) {
        if (!(elf.onCall() && week.hasChristmasEve())) {
            return Optional.empty();
        }
        if (elf.restHours() < MINIMUM_REST_HOURS) {
            return Optional.of(new Payout.Refused("Not enough rest for " + elf.id()));
        }
        return Optional.of(new Payout.Paid(onCall(elf, week)));
    }

    private static Pay onCall(Elf elf, Week week) {
        double multiplier = elf.worksNights() ? NIGHT_MULTIPLIER : DAY_MULTIPLIER;
        return new Pay(elf.id(), week, elf.loggedHours() * elf.baseRate() * multiplier, "ON-CALL");
    }

    private OnCallPay() {
    }
}
