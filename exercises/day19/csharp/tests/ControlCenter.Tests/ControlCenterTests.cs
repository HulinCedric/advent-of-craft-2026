using Microsoft.Playwright;

namespace ControlCenter.Tests;

public class ControlCenterTests(ControlCenterServer server) : ControlCenterPageTest(server)
{
    [Fact]
    public async Task Shows_the_state_of_every_system_in_town()
    {
        await Page.GotoAsync("/");

        await Expect(Page.GetByRole(AriaRole.Heading, new() { Level = 2 })).ToHaveTextAsync(
        [
            "Frost Reservoir",
            "Payroll",
            "Control Center",
            "Water network",
            "Factory",
            "Sleigh dispatch",
        ]);
    }

    [Fact]
    public async Task Keeps_Alberons_night_notes_after_a_reload()
    {
        await Page.GotoAsync("/");
        var notes = Page.GetByRole(AriaRole.Textbox, new() { Name = "Night notes: Water network" });
        await notes.ClearAsync();

        await notes.PressSequentiallyAsync("Pumps restarted at the valve");
        await Expect(Page.GetByRole(AriaRole.Status)).ToHaveTextAsync("All changes saved");
        await Page.ReloadAsync();

        await Expect(notes).ToHaveValueAsync("Pumps restarted at the valve");
    }
}
