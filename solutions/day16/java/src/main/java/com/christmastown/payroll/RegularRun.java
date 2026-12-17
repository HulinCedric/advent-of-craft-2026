package com.christmastown.payroll;

import java.util.function.BiFunction;

final class RegularRun {

    static Payout payoutFor(Elf elf, Week week, BiFunction<Elf, Week, Pay> regularPay) {
        return EveryRun.payoutFor(elf, week)
                .or(() -> NightRest.refusalFor(elf, week))
                .or(() -> WeeklyCap.refusalFor(elf))
                .orElseGet(() -> new Payout.Paid(regularPay.apply(elf, week)));
    }

    private RegularRun() {
    }
}
