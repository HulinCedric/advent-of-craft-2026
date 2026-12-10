package com.christmastown.payroll

class WorkCalendar private constructor(private val weeklyLimit: Double) {

    fun hoursWorked(elf: Elf): Double = minOf(elf.loggedHours, weeklyLimit)

    companion object {
        fun standard() = WorkCalendar(40.0)

        fun peak() = WorkCalendar(48.0)

        fun workshop() = WorkCalendar(Double.MAX_VALUE)
    }
}
