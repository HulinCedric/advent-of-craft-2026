package com.christmastown.payroll.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.christmastown.payroll.Elf;
import com.christmastown.payroll.NightShiftPayrun;
import com.christmastown.payroll.OvertimePayrun;
import com.christmastown.payroll.Pay;
import com.christmastown.payroll.Payout;
import com.christmastown.payroll.Payrun;
import com.christmastown.payroll.PeakSeasonPayrun;
import com.christmastown.payroll.StandardPayrun;
import com.christmastown.payroll.Week;
import io.cucumber.java.ParameterType;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.LocalDate;

public class PayrollSteps {

    private static final Week CHRISTMAS_WEEK = new Week(LocalDate.of(2026, 12, 21));
    private static final Week ORDINARY_WEEK = new Week(LocalDate.of(2026, 12, 7));

    private double rate;
    private double loggedHours;
    private double restHours = 12;
    private boolean worksNights;
    private boolean onCall;
    private Payout payout;

    @ParameterType("standard|night shift|peak season|overtime")
    public Payrun payrun(String name) {
        return switch (name) {
            case "standard" -> new StandardPayrun();
            case "night shift" -> new NightShiftPayrun();
            case "peak season" -> new PeakSeasonPayrun();
            default -> new OvertimePayrun();
        };
    }

    @Given("a day elf paid {double} an hour who logged {double} hours")
    public void aDayElf(double rate, double loggedHours) {
        anElf(rate, loggedHours, false);
    }

    @Given("a night elf paid {double} an hour who logged {double} hours")
    public void aNightElf(double rate, double loggedHours) {
        anElf(rate, loggedHours, true);
    }

    @Given("the elf is on call")
    public void theElfIsOnCall() {
        onCall = true;
    }

    @Given("the elf had {double} hours of rest")
    public void theElfHadHoursOfRest(double restHours) {
        this.restHours = restHours;
    }

    @When("the {payrun} run pays the elf for Christmas week")
    public void theRunPaysForChristmasWeek(Payrun payrun) {
        payFor(payrun, CHRISTMAS_WEEK);
    }

    @When("the {payrun} run pays the elf for an ordinary week")
    public void theRunPaysForAnOrdinaryWeek(Payrun payrun) {
        payFor(payrun, ORDINARY_WEEK);
    }

    @Then("the elf is paid {double}")
    public void theElfIsPaid(double amount) {
        shouldBePaid(amount);
    }

    @Then("the elf is paid {double} on call")
    public void theElfIsPaidOnCall(double amount) {
        assertEquals("ON-CALL", shouldBePaid(amount).kind());
    }

    @Then("the run refuses the elf for lack of night rest")
    public void theRunRefusesForLackOfNightRest() {
        assertEquals(new Payout.Refused("Not enough night rest for e99"), payout);
    }

    @Then("the elf is refused under Article 1")
    public void theElfIsRefusedUnderArticle1() {
        assertEquals(new Payout.Refused("Not enough rest for e99"), payout);
    }

    private void anElf(double rate, double loggedHours, boolean worksNights) {
        this.rate = rate;
        this.loggedHours = loggedHours;
        this.worksNights = worksNights;
    }

    private Pay shouldBePaid(double amount) {
        Pay pay = assertInstanceOf(Payout.Paid.class, payout).pay();
        assertEquals(amount, pay.amount(), 0.001);
        return pay;
    }

    private void payFor(Payrun payrun, Week week) {
        Elf elf = new Elf("e99", "Sprig", rate, loggedHours, restHours, worksNights, onCall);
        payout = payrun.payoutFor(elf, week);
    }
}
