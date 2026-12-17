package com.christmastown.payroll

class Pay(val elfId: String, val week: Week, amount: Double, val kind: String) {
    val amount: Double = Math.round(amount * 100.0) / 100.0
}
