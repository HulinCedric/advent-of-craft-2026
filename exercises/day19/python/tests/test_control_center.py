from playwright.sync_api import Page, expect


def test_shows_the_state_of_every_system_in_town(page: Page) -> None:
    page.goto("/")

    expect(page.get_by_role("heading", level=2)).to_have_text([
        "Frost Reservoir",
        "Payroll",
        "Control Center",
        "Water network",
        "Factory",
        "Sleigh dispatch",
    ])


def test_keeps_alberons_night_notes_after_a_reload(page: Page) -> None:
    page.goto("/")
    notes = page.get_by_role("textbox", name="Night notes: Water network")
    notes.clear()

    notes.press_sequentially("Pumps restarted at the valve")
    expect(page.get_by_role("status")).to_have_text("All changes saved")
    page.reload()

    expect(notes).to_have_value("Pumps restarted at the valve")
