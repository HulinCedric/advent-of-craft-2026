package com.christmastown.payroll

sealed interface Payout {
    data class Paid(val pay: Pay) : Payout
    data class Refused(val reason: String) : Payout
}
