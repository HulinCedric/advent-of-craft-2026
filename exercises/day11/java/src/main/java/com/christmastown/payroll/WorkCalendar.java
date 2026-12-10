package com.christmastown.payroll;

public final class WorkCalendar {

    private final double weeklyLimit;

    private WorkCalendar(double weeklyLimit) {
        this.weeklyLimit = weeklyLimit;
    }

    public static WorkCalendar standard() {
        return new WorkCalendar(40);
    }

    public static WorkCalendar peak() {
        return new WorkCalendar(48);
    }

    public static WorkCalendar workshop() {
        return new WorkCalendar(Double.MAX_VALUE);
    }

    public double hoursWorked(Elf elf) {
        return Math.min(elf.loggedHours(), weeklyLimit);
    }
}
