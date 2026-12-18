# The Control Center (C#)

The Control Center dashboard: a small ASP.NET Core server (`src/ControlCenter/`) serving a plain JS front
(`src/ControlCenter/public/`), with Playwright end-to-end tests (`tests/ControlCenter.Tests/`) and a GitHub Actions
workflow (`.github/workflows/ci.yml`).

## Prerequisites (before the clock starts)

- .NET 10 SDK.
- A GitHub account only for the bonus. `dotnet test -e CI=true` runs the tests locally as the pipeline does.
- The dependencies and the Playwright browser, installed once (a few hundred MB):

```bash
dotnet build
dotnet run playwright.cs -- install chromium
```

## Commands

| What | Command |
|---|---|
| Run the Control Center (dev) | `dotnet run --project src/ControlCenter`, then open http://localhost:3000 |
| Run it as shipped | `dotnet run --project src/ControlCenter --launch-profile start` |
| End-to-end tests | `dotnet test` |
| One test | `dotnet test --filter "FullyQualifiedName~night_notes"` |
| The tests as the pipeline runs them | `dotnet test -e CI=true` |
| Open a trace | `dotnet run playwright.cs -- show-trace <trace.zip>` |
| Record a test | `dotnet run playwright.cs -- codegen http://localhost:3000` |

## Where things are

| In the brief | Here |
|---|---|
| The Playwright config | `tests/ControlCenter.Tests/PlaywrightConfig.cs` |
| The dashboard (`public/`) | `src/ControlCenter/public/` |
| The town archive (another team's service) | `src/ControlCenter/TownArchive.cs` |
| The proud elf's tests | `tests/ControlCenter.Tests/ControlCenterTests.cs` |
| The traces, when Playwright keeps them | `tests/ControlCenter.Tests/TestResults/playwright/` |

## Bonus: GitHub Actions

GitHub only runs workflows from `.github/workflows/` at the root of a repository, so this folder needs a repository of
its own. Create an empty one on your account, commit your work where you are, then push just this folder from the root of
the repository you work in:

```bash
git subtree push --prefix <path to this folder> https://github.com/<you>/<new repository>.git main
```

Open the **Actions** tab of the new repository: each push starts the pipeline. Commit, then run the same command after each
change.
