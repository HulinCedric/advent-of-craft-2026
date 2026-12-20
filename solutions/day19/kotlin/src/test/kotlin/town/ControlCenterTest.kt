package town

import com.microsoft.playwright.Page
import com.microsoft.playwright.Route
import com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat
import com.microsoft.playwright.junit.UsePlaywright
import com.microsoft.playwright.options.AriaRole
import kotlin.test.Test

@UsePlaywright(PlaywrightConfig::class)
class ControlCenterTest {
    @Test
    fun `shows the state of every system in town`(page: Page) {
        page.navigate("/")

        assertThat(page.getByRole(AriaRole.HEADING, Page.GetByRoleOptions().setLevel(2))).hasText(
            arrayOf(
                "Frost Reservoir",
                "Payroll",
                "Control Center",
                "Water network",
                "Factory",
                "Sleigh dispatch",
            ),
        )
    }

    @Test
    fun `keeps Alberon's night notes after a reload`(page: Page) {
        page.navigate("/")
        val notes = page.getByRole(AriaRole.TEXTBOX, Page.GetByRoleOptions().setName("Night notes: Water network"))
        notes.clear()

        notes.pressSequentially("Pumps restarted at the valve")
        assertThat(page.getByRole(AriaRole.STATUS)).hasText("All changes saved")
        page.reload()

        assertThat(notes).hasValue("Pumps restarted at the valve")
    }

    @Test
    fun `a slow save never overwrites a later one`(page: Page) {
        val held = mutableListOf<Route>()
        page.route("**/api/systems/*/notes") { route ->
            if (held.isEmpty()) held += route else route.resume()
        }
        page.navigate("/")
        val notes = page.getByRole(AriaRole.TEXTBOX, Page.GetByRoleOptions().setName("Night notes: Sleigh dispatch"))
        notes.clear()

        notes.pressSequentially("Runners waxed")
        page.waitForTimeout(1000.0)
        held.first().resume()
        assertThat(page.getByRole(AriaRole.STATUS)).hasText("All changes saved")
        page.reload()

        assertThat(notes).hasValue("Runners waxed")
    }
}
