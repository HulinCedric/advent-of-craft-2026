package christmastown.payroll.acceptance

import java.time.LocalDate

import christmastown.payroll.*
import io.cucumber.scala.{EN, ScalaDsl}
import org.junit.Assert.assertEquals

class PayrollSteps extends ScalaDsl with EN:

  private val ChristmasWeek = Week(LocalDate.of(2026, 12, 21))
  private val OrdinaryWeek = Week(LocalDate.of(2026, 12, 7))

  private var rate = 0.0
  private var loggedHours = 0.0
  private var restHours = 12.0
  private var worksNights = false
  private var onCall = false
  private var payout: Payout = null

  ParameterType("payrun", "standard|night shift|peak season|overtime") { (name: String) =>
    name match
      case "standard" => StandardPayrun()
      case "night shift" => NightShiftPayrun()
      case "peak season" => PeakSeasonPayrun()
      case _ => OvertimePayrun()
  }

  Given("a day elf paid {double} an hour who logged {double} hours") { (rate: Double, loggedHours: Double) =>
    anElf(rate, loggedHours, worksNights = false)
  }

  Given("a night elf paid {double} an hour who logged {double} hours") { (rate: Double, loggedHours: Double) =>
    anElf(rate, loggedHours, worksNights = true)
  }

  Given("the elf is on call") { () =>
    onCall = true
  }

  Given("the elf had {double} hours of rest") { (restHours: Double) =>
    this.restHours = restHours
  }

  When("the {payrun} run pays the elf for Christmas week") { (payrun: Payrun) =>
    payFor(payrun, ChristmasWeek)
  }

  When("the {payrun} run pays the elf for an ordinary week") { (payrun: Payrun) =>
    payFor(payrun, OrdinaryWeek)
  }

  Then("the elf is paid {double}") { (amount: Double) =>
    shouldBePaid(amount)
  }

  Then("the elf is paid {double} on call") { (amount: Double) =>
    assertEquals("ON-CALL", shouldBePaid(amount).kind)
  }

  Then("the run refuses the elf for lack of night rest") { () =>
    assertEquals(Payout.Refused("Not enough night rest for e99"), payout)
  }

  Then("the elf is refused under Article 1") { () =>
    assertEquals(Payout.Refused("Not enough rest for e99"), payout)
  }

  private def anElf(rate: Double, loggedHours: Double, worksNights: Boolean): Unit =
    this.rate = rate
    this.loggedHours = loggedHours
    this.worksNights = worksNights

  private def payFor(payrun: Payrun, week: Week): Unit =
    val elf = Elf("e99", "Sprig", rate, loggedHours, restHours, worksNights, onCall)
    payout = payrun.payoutFor(elf, week)

  private def shouldBePaid(amount: Double): Pay =
    payout match
      case Payout.Paid(pay) =>
        assertEquals(amount, pay.amount, 0.001)
        pay
      case other => throw AssertionError(s"expected a pay, got $other")
