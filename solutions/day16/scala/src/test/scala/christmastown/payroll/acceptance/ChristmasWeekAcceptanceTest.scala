package christmastown.payroll.acceptance

import io.cucumber.junit.{Cucumber, CucumberOptions}
import org.junit.runner.RunWith

@RunWith(classOf[Cucumber])
@CucumberOptions(
  features = Array("classpath:acceptance"),
  glue = Array("christmastown.payroll.acceptance"),
  plugin = Array("pretty", "summary")
)
class ChristmasWeekAcceptanceTest
