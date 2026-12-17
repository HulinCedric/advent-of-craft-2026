package com.christmastown.payroll;

public record Pay(String elfId, Week week, double amount, String kind) {

    public Pay {
        amount = Math.round(amount * 100.0) / 100.0;
    }
}
