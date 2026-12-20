# The Control Center (Java)

The Control Center dashboard: a small Javalin server (`src/main/java/town/`) serving a plain JS front (`public/`), with
Playwright end-to-end tests (`src/test/java/town/`) and a GitHub Actions workflow (`.github/workflows/ci.yml`).

## Prerequisites (before the clock starts)

- JDK 21 or later, Maven 3.9 or later.
- A GitHub account only for the bonus. `mvn test -Pci` runs the tests locally as the pipeline does.
- The dependencies and the Playwright browser, installed once (a few hundred MB):

```bash
mvn test-compile exec:java@playwright "-Dexec.args=install chromium"
```

## Commands

| What | Command |
|---|---|
| Run the Control Center (dev) | `mvn compile exec:java@dev`, then open http://localhost:3000 |
| Run it as shipped | `mvn compile exec:java@start` |
| End-to-end tests | `mvn test` |
| One test | `mvn test "-Dtest=ControlCenterTest#keeps_alberons_night_notes_after_a_reload"` |
| The tests as the pipeline runs them | `mvn test -Pci` |
| Open a trace | `mvn exec:java@playwright "-Dexec.args=show-trace <trace.zip>"` |
| Record a test | `mvn exec:java@playwright "-Dexec.args=codegen http://localhost:3000"` |

## Where things are

| In the brief | Here |
|---|---|
| The Playwright config | `src/test/java/town/PlaywrightConfig.java` |
| The town archive (another team's service) | `src/main/java/town/TownArchive.java` |
| The proud elf's tests | `src/test/java/town/ControlCenterTest.java` |
| The traces, when Playwright keeps them | `target/test-results/` |

<details><summary>Stuck on Hint 3 in Java?</summary>

Playwright for Java runs a `page.route` handler on the test's own thread: sleeping in it slows every request, not one.
Keep the `Route` you want to slow down, and call `resume()` on it later.
</details>

## Bonus: GitHub Actions

GitHub only runs workflows from `.github/workflows/` at the root of a repository, so this folder needs a repository of
its own. Create an empty one on your account, commit your work where you are, then push just this folder from the root of
the repository you work in:

```bash
git subtree push --prefix <path to this folder> https://github.com/<you>/<new repository>.git main
```

Open the **Actions** tab of the new repository: each push starts the pipeline. Commit, then run the same command after each
change.
