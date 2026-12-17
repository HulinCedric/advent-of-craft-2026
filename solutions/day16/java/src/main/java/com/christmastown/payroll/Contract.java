package com.christmastown.payroll;

import java.util.Optional;

final class Contract {

    static Optional<Payout> refusalFor(Elf elf) {
        return elf.baseRate() <= 0
                ? Optional.of(new Payout.Refused("No valid contract for " + elf.id()))
                : Optional.empty();
    }

    private Contract() {
    }
}
