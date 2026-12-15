package christmastown.payroll.acceptance

import java.time.LocalDate

import christmastown.payroll.{Elf, Pay, StandardPayrun, Week}
import io.cucumber.scala.{EN, ScalaDsl}
import org.junit.Assert.assertEquals

class PayrollSteps extends ScalaDsl with EN:

  private val ChristmasWeek = Week(LocalDate.of(2026, 12, 21))

  private var rate = 0.0
  private var loggedHours = 0.0
  private var onCall = false
  private var pay: Pay = null

  Given("a day elf paid {double} an hour who logged {double} hours") { (rate: Double, loggedHours: Double) =>
    this.rate = rate
    this.loggedHours = loggedHours
  }

  Given("the elf is on call") { () =>
    onCall = true
  }

  When("the standard run pays the elf for Christmas week") { () =>
    val elf = Elf("e99", "Sprig", rate, loggedHours, 12, false, onCall)
    pay = StandardPayrun().pay(elf, ChristmasWeek)
  }

  Then("the elf is paid {double} on call") { (amount: Double) =>
    assertEquals(amount, pay.amount, 0.001)
    assertEquals("ON-CALL", pay.kind)
  }
