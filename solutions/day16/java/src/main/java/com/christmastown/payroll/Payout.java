package com.christmastown.payroll;

public sealed interface Payout {

    record Paid(Pay pay) implements Payout {
    }

    record Refused(String reason) implements Payout {
    }
}
