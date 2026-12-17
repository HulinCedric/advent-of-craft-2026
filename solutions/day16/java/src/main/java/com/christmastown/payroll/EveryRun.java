package com.christmastown.payroll;

import java.util.Optional;

final class EveryRun {

    static Optional<Payout> payoutFor(Elf elf, Week week) {
        return Contract.refusalFor(elf)
                .or(() -> OnCallPay.payoutFor(elf, week));
    }

    private EveryRun() {
    }
}
