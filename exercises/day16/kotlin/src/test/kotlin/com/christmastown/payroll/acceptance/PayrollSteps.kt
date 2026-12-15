package com.christmastown.payroll.acceptance

import com.christmastown.payroll.Elf
import com.christmastown.payroll.Pay
import com.christmastown.payroll.StandardPayrun
import com.christmastown.payroll.Week
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import java.time.LocalDate
import kotlin.test.assertEquals

class PayrollSteps {

    private var rate = 0.0
    private var loggedHours = 0.0
    private var onCall = false
    private lateinit var pay: Pay

    @Given("a day elf paid {double} an hour who logged {double} hours")
    fun aDayElf(rate: Double, loggedHours: Double) {
        this.rate = rate
        this.loggedHours = loggedHours
    }

    @Given("the elf is on call")
    fun theElfIsOnCall() {
        onCall = true
    }

    @When("the standard run pays the elf for Christmas week")
    fun theStandardRunPaysForChristmasWeek() {
        val elf = Elf("e99", "Sprig", rate, loggedHours, 12.0, worksNights = false, onCall = onCall)
        pay = StandardPayrun().pay(elf, CHRISTMAS_WEEK)
    }

    @Then("the elf is paid {double} on call")
    fun theElfIsPaidOnCall(amount: Double) {
        assertEquals(amount, pay.amount, 0.001)
        assertEquals("ON-CALL", pay.kind)
    }

    private companion object {
        val CHRISTMAS_WEEK = Week(LocalDate.of(2026, 12, 21))
    }
}
