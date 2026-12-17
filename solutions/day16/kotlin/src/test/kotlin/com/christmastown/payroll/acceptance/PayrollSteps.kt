package com.christmastown.payroll.acceptance

import com.christmastown.payroll.Elf
import com.christmastown.payroll.NightShiftPayrun
import com.christmastown.payroll.OvertimePayrun
import com.christmastown.payroll.Pay
import com.christmastown.payroll.Payout
import com.christmastown.payroll.Payrun
import com.christmastown.payroll.PeakSeasonPayrun
import com.christmastown.payroll.StandardPayrun
import com.christmastown.payroll.Week
import io.cucumber.java.ParameterType
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertIs

class PayrollSteps {

    private var rate = 0.0
    private var loggedHours = 0.0
    private var restHours = 12.0
    private var worksNights = false
    private var onCall = false
    private lateinit var payout: Payout

    @ParameterType("standard|night shift|peak season|overtime")
    fun payrun(name: String): Payrun = when (name) {
        "standard" -> StandardPayrun()
        "night shift" -> NightShiftPayrun()
        "peak season" -> PeakSeasonPayrun()
        else -> OvertimePayrun()
    }

    @Given("a day elf paid {double} an hour who logged {double} hours")
    fun aDayElf(rate: Double, loggedHours: Double) = anElf(rate, loggedHours, worksNights = false)

    @Given("a night elf paid {double} an hour who logged {double} hours")
    fun aNightElf(rate: Double, loggedHours: Double) = anElf(rate, loggedHours, worksNights = true)

    @Given("the elf is on call")
    fun theElfIsOnCall() {
        onCall = true
    }

    @Given("the elf had {double} hours of rest")
    fun theElfHadHoursOfRest(restHours: Double) {
        this.restHours = restHours
    }

    @When("the {payrun} run pays the elf for Christmas week")
    fun theRunPaysForChristmasWeek(payrun: Payrun) = payFor(payrun, CHRISTMAS_WEEK)

    @When("the {payrun} run pays the elf for an ordinary week")
    fun theRunPaysForAnOrdinaryWeek(payrun: Payrun) = payFor(payrun, ORDINARY_WEEK)

    @Then("the elf is paid {double}")
    fun theElfIsPaid(amount: Double) {
        shouldBePaid(amount)
    }

    @Then("the elf is paid {double} on call")
    fun theElfIsPaidOnCall(amount: Double) {
        assertEquals("ON-CALL", shouldBePaid(amount).kind)
    }

    @Then("the run refuses the elf for lack of night rest")
    fun theRunRefusesForLackOfNightRest() {
        assertEquals(Payout.Refused("Not enough night rest for e99"), payout)
    }

    @Then("the elf is refused under Article 1")
    fun theElfIsRefusedUnderArticle1() {
        assertEquals(Payout.Refused("Not enough rest for e99"), payout)
    }

    private fun anElf(rate: Double, loggedHours: Double, worksNights: Boolean) {
        this.rate = rate
        this.loggedHours = loggedHours
        this.worksNights = worksNights
    }

    private fun shouldBePaid(amount: Double): Pay {
        val pay = assertIs<Payout.Paid>(payout).pay
        assertEquals(amount, pay.amount, 0.001)
        return pay
    }

    private fun payFor(payrun: Payrun, week: Week) {
        val elf = Elf("e99", "Sprig", rate, loggedHours, restHours, worksNights, onCall)
        payout = payrun.payoutFor(elf, week)
    }

    private companion object {
        val CHRISTMAS_WEEK = Week(LocalDate.of(2026, 12, 21))
        val ORDINARY_WEEK = Week(LocalDate.of(2026, 12, 7))
    }
}
