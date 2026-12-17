package com.christmastown.payroll;

import java.util.Optional;

final class NightRest {

    private static final double MINIMUM_REST_HOURS = 8;

    static Optional<Payout> refusalFor(Elf elf, Week week) {
        return week.hasChristmasEve() && elf.worksNights() && elf.restHours() < MINIMUM_REST_HOURS
                ? Optional.of(new Payout.Refused("Not enough night rest for " + elf.id()))
                : Optional.empty();
    }

    private NightRest() {
    }
}
