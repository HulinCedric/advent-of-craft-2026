package com.christmastown.payroll;

import java.util.Optional;

final class WeeklyCap {

    static final double HOURS = 48;

    static Optional<Payout> refusalFor(Elf elf) {
        return elf.loggedHours() > HOURS
                ? Optional.of(new Payout.Refused("Timesheet above weekly cap for " + elf.id()))
                : Optional.empty();
    }

    private WeeklyCap() {
    }
}
