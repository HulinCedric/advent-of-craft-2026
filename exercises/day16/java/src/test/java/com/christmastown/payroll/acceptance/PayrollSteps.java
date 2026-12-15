package com.christmastown.payroll.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.christmastown.payroll.Elf;
import com.christmastown.payroll.Pay;
import com.christmastown.payroll.StandardPayrun;
import com.christmastown.payroll.Week;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.LocalDate;

public class PayrollSteps {

    private static final Week CHRISTMAS_WEEK = new Week(LocalDate.of(2026, 12, 21));

    private double rate;
    private double loggedHours;
    private boolean onCall;
    private Pay pay;

    @Given("a day elf paid {double} an hour who logged {double} hours")
    public void aDayElf(double rate, double loggedHours) {
        this.rate = rate;
        this.loggedHours = loggedHours;
    }

    @Given("the elf is on call")
    public void theElfIsOnCall() {
        this.onCall = true;
    }

    @When("the standard run pays the elf for Christmas week")
    public void theStandardRunPaysForChristmasWeek() {
        Elf elf = new Elf("e99", "Sprig", rate, loggedHours, 12, false, onCall);
        pay = new StandardPayrun().pay(elf, CHRISTMAS_WEEK);
    }

    @Then("the elf is paid {double} on call")
    public void theElfIsPaidOnCall(double amount) {
        assertEquals(amount, pay.amount(), 0.001);
        assertEquals("ON-CALL", pay.kind());
    }
}
