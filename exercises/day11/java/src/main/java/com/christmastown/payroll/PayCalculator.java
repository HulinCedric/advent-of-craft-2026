package com.christmastown.payroll;

public class PayCalculator {

    private static final double WEEKLY_CAP = 48;

    public Pay computePay(Elf e, Week w, boolean overtime, boolean nightShift, boolean seasonal) {
        checkContract(e);
        if (!overtime) {
            checkWeeklyCap(e);
        }
        WorkCalendar cal = overtime
                ? WorkCalendar.workshop()
                : (seasonal ? WorkCalendar.peak() : WorkCalendar.standard());
        double hours = cal.hoursWorked(e);
        double rate = e.baseRate();
        if (overtime) {
            rate *= nightShift ? 2.0 : 1.5;
        }
        if (seasonal && !overtime) {
            rate *= 1.1;
        }
        if (nightShift && !overtime) {
            rate += 0.8;
        }
        return new Pay(e.id(), w, round(hours * rate), overtime ? "OT" : "REG");
    }

    private void checkContract(Elf e) {
        if (e.baseRate() <= 0) {
            throw new IllegalArgumentException("No valid contract for " + e.id());
        }
    }

    private void checkWeeklyCap(Elf e) {
        if (e.loggedHours() > WEEKLY_CAP) {
            throw new IllegalStateException("Timesheet above weekly cap for " + e.id());
        }
    }

    private double round(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
