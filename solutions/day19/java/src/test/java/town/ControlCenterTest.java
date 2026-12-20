package town;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.junit.UsePlaywright;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@UsePlaywright(PlaywrightConfig.class)
class ControlCenterTest {

    @Test
    void shows_the_state_of_every_system_in_town(Page page) {
        page.navigate("/");

        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setLevel(2))).hasText(new String[]{
                "Frost Reservoir",
                "Payroll",
                "Control Center",
                "Water network",
                "Factory",
                "Sleigh dispatch"});
    }

    @Test
    void keeps_alberons_night_notes_after_a_reload(Page page) {
        page.navigate("/");
        Locator notes = page.getByRole(AriaRole.TEXTBOX,
                new Page.GetByRoleOptions().setName("Night notes: Water network"));
        notes.clear();

        notes.pressSequentially("Pumps restarted at the valve");
        assertThat(page.getByRole(AriaRole.STATUS)).hasText("All changes saved");
        page.reload();

        assertThat(notes).hasValue("Pumps restarted at the valve");
    }

    @Test
    void a_slow_save_never_overwrites_a_later_one(Page page) {
        List<Route> held = new ArrayList<>();
        page.route("**/api/systems/*/notes", route -> {
            if (held.isEmpty()) {
                held.add(route);
            } else {
                route.resume();
            }
        });
        page.navigate("/");
        Locator notes = page.getByRole(AriaRole.TEXTBOX,
                new Page.GetByRoleOptions().setName("Night notes: Sleigh dispatch"));
        notes.clear();

        notes.pressSequentially("Runners waxed");
        page.waitForTimeout(1000);
        held.getFirst().resume();
        assertThat(page.getByRole(AriaRole.STATUS)).hasText("All changes saved");
        page.reload();

        assertThat(notes).hasValue("Runners waxed");
    }
}
