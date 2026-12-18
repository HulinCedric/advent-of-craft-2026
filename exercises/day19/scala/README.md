# The Control Center (Scala)

The Control Center dashboard: a small Cask server (`src/main/scala/town/`) serving a plain JS front (`public/`), with
Playwright end-to-end tests (`src/test/scala/town/`) and a GitHub Actions workflow (`.github/workflows/ci.yml`).

## Prerequisites (before the clock starts)

- JDK 21 or later and sbt.
- A GitHub account only for the bonus. `sbt ci` runs the tests locally as the pipeline does.
- The dependencies and the Playwright browser, installed once (a few hundred MB):

```bash
sbt "playwright install chromium"
```

## Commands

| What | Command |
|---|---|
| Run the Control Center (dev) | `sbt "run --dev"`, then open http://localhost:3000 |
| Run it as shipped | `sbt run` |
| End-to-end tests | `sbt test` |
| One test | `sbt "testOnly town.ControlCenterSuite -- *night*"` |
| The tests as the pipeline runs them | `sbt ci` |
| Open a trace | `sbt "playwright show-trace <trace.zip>"` |
| Record a test | `sbt "playwright codegen http://localhost:3000"` |

## Where things are

| In the brief | Here |
|---|---|
| The Playwright config | `src/test/scala/town/PlaywrightConfig.scala` |
| The town archive (another team's service) | `src/main/scala/town/TownArchive.scala` |
| The proud elf's tests | `src/test/scala/town/ControlCenterSuite.scala` |
| The traces, when Playwright keeps them | `target/test-results/` |

<details><summary>Stuck on Hint 3 in Scala?</summary>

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
