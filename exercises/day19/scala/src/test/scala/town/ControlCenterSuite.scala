package town

import com.microsoft.playwright.Page
import com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat
import com.microsoft.playwright.options.AriaRole

class ControlCenterSuite extends PageSuite:

  pageTest("shows the state of every system in town") { page =>
    page.navigate("/")

    assertThat(page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setLevel(2))).hasText(
      Array(
        "Frost Reservoir",
        "Payroll",
        "Control Center",
        "Water network",
        "Factory",
        "Sleigh dispatch"
      )
    )
  }

  pageTest("keeps Alberon's night notes after a reload") { page =>
    page.navigate("/")
    val notes = page.getByRole(AriaRole.TEXTBOX, Page.GetByRoleOptions().setName("Night notes: Water network"))
    notes.clear()

    notes.pressSequentially("Pumps restarted at the valve")
    assertThat(page.getByRole(AriaRole.STATUS)).hasText("All changes saved")
    page.reload()

    assertThat(notes).hasValue("Pumps restarted at the valve")
  }
