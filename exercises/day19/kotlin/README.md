# The Control Center (Kotlin)

The Control Center dashboard: a small Ktor server (`src/main/kotlin/town/`) serving a plain JS front (`public/`), with
Playwright end-to-end tests (`src/test/kotlin/town/`) and a GitHub Actions workflow (`.github/workflows/ci.yml`).

## Prerequisites (before the clock starts)

- JDK 21 or later (Gradle comes with the wrapper; on Windows, use `gradlew.bat`).
- A GitHub account only for the bonus. `./gradlew ci` runs the tests locally as the pipeline does.
- The dependencies and the Playwright browser, installed once (a few hundred MB):

```bash
./gradlew playwright --args="install chromium"
```

## Commands

| What | Command |
|---|---|
| Run the Control Center (dev) | `./gradlew run --args="--dev"`, then open http://localhost:3000 |
| Run it as shipped | `./gradlew run` |
| End-to-end tests | `./gradlew test` |
| One test | `./gradlew test --tests "*night notes*"` |
| The tests as the pipeline runs them | `./gradlew ci` |
| Open a trace | `./gradlew playwright --args="show-trace '<trace.zip>'"` |
| Record a test | `./gradlew playwright --args="codegen http://localhost:3000"` |

## Where things are

| In the brief | Here |
|---|---|
| The Playwright config | `src/test/kotlin/town/PlaywrightConfig.kt` |
| The town archive (another team's service) | `src/main/kotlin/town/TownArchive.kt` |
| The proud elf's tests | `src/test/kotlin/town/ControlCenterTest.kt` |
| The traces, when Playwright keeps them | `build/test-results/playwright/` |

<details><summary>Stuck on Hint 3 in Kotlin?</summary>

Playwright's Java library runs a `page.route` handler on the test's own thread: sleeping in it slows every request, not one.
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
