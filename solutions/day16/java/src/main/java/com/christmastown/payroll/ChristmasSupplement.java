package com.christmastown.payroll;

final class ChristmasSupplement {

    private static final double PER_PAID_HOUR = 0.50;
    private static final double ON_FIRST_PAID_HOURS = 20;

    static double forHours(double paidHours, Week week) {
        return week.hasChristmasEve() ? PER_PAID_HOUR * Math.min(paidHours, ON_FIRST_PAID_HOURS) : 0;
    }

    private ChristmasSupplement() {
    }
}
