# Day 19: The Flaky Control Center

The team says the test is flaky. Before you believe them, ask what it's trying to tell you.
The examples below are in TypeScript. The dashboard is the same JavaScript on every stack.

## 1. Run the pipeline locally

```text
npm test          2 passed
npm run ci        1 failed, 1 passed
```

```text
Expected: "Pumps restarted at the valve"
Received: "P"
```

Run it again: `"P"` again. Alberon typed 28 characters and the Control Center kept the first one. That isn't random.

> ⚠️ Try `npm run ci -- --retries=2`. The pipeline turns green:
>
> ```text
> 1 flaky
> 1 passed
> ```
>
> The first try woke the server up, so the second one passed. Nothing is fixed, and Alberon still loses his notes every
> time the Control Center restarts.

*Why:* **green has to mean something.** Here it means "it works the second time".

## 2. Look at what the dashboard sends

Ask Playwright to keep a trace when a test fails, in `playwright.config.ts`:

```ts
    trace: "retain-on-failure",
```

Run `npm run ci` again, open the trace and go to the network calls. The dashboard saves on every keystroke. Here are the
first five:

| Save | Sent at | Done at |
|---|---:|---:|
| `P` | 52 ms | **924 ms** |
| `Pu` | 53 ms | 114 ms |
| `Pum` | 54 ms | 114 ms |
| `Pump` | 55 ms | 115 ms |
| `Pumps` | 56 ms | 115 ms |

On a server that has just started, the first save is slow. It leaves first, arrives last, and overwrites everything.
The elf's laptop runs the dev server, where no save is slow.

*Why:* **the test was right.** It did what Alberon does, and it found a bug that would have cost him his notes.

> ⚠️ Typing slower, or replacing the keystrokes with `fill()`, also turns the pipeline green. The test gets gentler, the
> bug stays.

## 3. Make it fail every time

A slow first save is all it takes. Don't wait for the server to be slow: slow that save down yourself.

```ts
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
```

Run it **before** you fix anything, with `npm test`, on the dev server:

```text
Expected: "Runners waxed"
Received: "R"
```

Same bug, on any machine, every time.

*Why:* **if you can make it fail whenever you want, you know the cause.** You'll also know when it's gone.

> ⚠️ In Java, Kotlin, Scala and Python, sleeping in the route handler slows every save down. They stay in order and the
> test passes on the broken dashboard. Hold the first save, and let it go once the others are through:
>
> ```java
>         List<Route> held = new ArrayList<>();
>         page.route("**/api/systems/*/notes", route -> {
>             if (held.isEmpty()) {
>                 held.add(route);
>             } else {
>                 route.resume();
>             }
>         });
>
>         notes.pressSequentially("Runners waxed");
>         page.waitForTimeout(1000);
>         held.getFirst().resume();
> ```

## 4. Save in order

Before, every keystroke sent its own save without waiting for the others:

```js
async function saveNotes(systemId, text) {
  pendingSaves++;
  showSaveState();
  try {
    await fetch(`/api/systems/${systemId}/notes`, {
      method: "PUT",
      headers: { "content-type": "application/json" },
      body: JSON.stringify({ text }),
    });
  } finally {
    pendingSaves--;
    showSaveState();
  }
}
```

After, each save waits for the one before it:

```js
let savesInOrder = Promise.resolve();
```

```js
function putNotes(systemId, text) {
  return fetch(`/api/systems/${systemId}/notes`, {
    method: "PUT",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({ text }),
  });
}

function saveNotes(systemId, text) {
  pendingSaves++;
  showSaveState();
  savesInOrder = savesInOrder
    .then(() => putNotes(systemId, text))
    .catch((error) => console.error("Night notes not saved", error))
    .finally(() => {
      pendingSaves--;
      showSaveState();
    });
}
```

The last thing Alberon types is now the last thing saved. `npm test` and `npm run ci` are both green, with no retries,
and the elf's tests haven't changed.

*Why:* any slow network can do what the cold server did. Fix the dashboard, and the speed of the server stops mattering.

> Variation: keep one save in flight, and when it's done, send only the latest text. Same guarantee, fewer requests.

> ⚠️ Waiting until Alberon pauses before saving (a *debounce*) makes the bug rarer. A slow save can still land after a
> newer one.

## Going further

Got five more minutes? Push it to GitHub. This time the job stops before any test runs:

```text
Executable doesn't exist
```

The elf had a browser on his laptop. GitHub's machine starts without one. Install it, and keep the report when something
fails:

```yaml
      - run: npm ci
      - run: npx playwright install --with-deps chromium
      - run: npx playwright test
      - uses: actions/upload-artifact@v4
        if: failure()
        with:
          name: playwright-report
          path: |
            playwright-report/
            test-results/
          retention-days: 7
```

*Why:* the next time the pipeline is red, the evidence is already there. Nobody has to rerun it to find out.

## The final code

You should end up with this `app.js`, plus the test from step 3:

```js
const saveState = document.getElementById("save-state");
let pendingSaves = 0;
let savesInOrder = Promise.resolve();

const statusLabels = { down: "Down", "in-progress": "In progress", restored: "Restored" };

function showSaveState() {
  saveState.textContent = pendingSaves > 0 ? "Saving…" : "All changes saved";
}

function putNotes(systemId, text) {
  return fetch(`/api/systems/${systemId}/notes`, {
    method: "PUT",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({ text }),
  });
}

function saveNotes(systemId, text) {
  pendingSaves++;
  showSaveState();
  savesInOrder = savesInOrder
    .then(() => putNotes(systemId, text))
    .catch((error) => console.error("Night notes not saved", error))
    .finally(() => {
      pendingSaves--;
      showSaveState();
    });
}

function renderSystem(system) {
  const item = document.createElement("li");
  item.className = "system";

  const title = document.createElement("h2");
  title.textContent = system.name;

  const status = document.createElement("span");
  status.className = `status ${system.status}`;
  status.textContent = statusLabels[system.status];

  const notes = document.createElement("textarea");
  notes.setAttribute("aria-label", `Night notes: ${system.name}`);
  notes.placeholder = "Night notes";
  notes.value = system.notes;
  notes.addEventListener("input", () => saveNotes(system.id, notes.value));

  item.append(title, status, notes);
  return item;
}

async function load() {
  const response = await fetch("/api/systems");
  const systems = await response.json();
  document.getElementById("systems").replaceChildren(...systems.map(renderSystem));
}

load();
```

[Java](../../solutions/day19/java/) · [C#](../../solutions/day19/csharp/) · [Kotlin](../../solutions/day19/kotlin/) · [TypeScript](../../solutions/day19/typescript/) ·
[Python](../../solutions/day19/python/) · [Scala](../../solutions/day19/scala/)

## Share your experience

- When did you stop believing the test was flaky?
- What did your agent want to do first? Did you let it?
- Is there a test at work that everybody just reruns?

## If you used an agent

You can assume it was used well if:

- you saw your new test fail before the fix, and you can say why it failed;
- you turned down at least one quick way to go green, and you know what it would have hidden;
- the elf's tests and the town archive haven't changed.

## What to remember

- **The test was right.** When someone calls a test flaky, treat it like a bug report.
- **Make it fail every time.** Then you know the cause, and you can prove the fix.
- **Green has to mean something.** A retry can turn the pipeline green and ship the bug.
