import { test, expect } from "@playwright/test";

test("shows the state of every system in town", async ({ page }) => {
  await page.goto("/");

  await expect(page.getByRole("heading", { level: 2 })).toHaveText([
    "Frost Reservoir",
    "Payroll",
    "Control Center",
    "Water network",
    "Factory",
    "Sleigh dispatch",
  ]);
});

test("keeps Alberon's night notes after a reload", async ({ page }) => {
  await page.goto("/");
  const notes = page.getByRole("textbox", { name: "Night notes: Water network" });
  await notes.clear();

  await notes.pressSequentially("Pumps restarted at the valve");
  await expect(page.getByRole("status")).toHaveText("All changes saved");
  await page.reload();

  await expect(notes).toHaveValue("Pumps restarted at the valve");
});

test("a slow save never overwrites a later one", async ({ page }) => {
  let firstSave = true;
  await page.route("**/api/systems/*/notes", async (route) => {
    if (firstSave) {
      firstSave = false;
      await new Promise((resolve) => setTimeout(resolve, 1000));
    }
    await route.continue();
  });
  await page.goto("/");
  const notes = page.getByRole("textbox", { name: "Night notes: Sleigh dispatch" });
  await notes.clear();

  await notes.pressSequentially("Runners waxed");
  await expect(page.getByRole("status")).toHaveText("All changes saved");
  await page.reload();

  await expect(notes).toHaveValue("Runners waxed");
});
