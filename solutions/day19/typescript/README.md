# The Control Center (TypeScript)

The Control Center dashboard: a small Node server (`src/`) serving a plain JS front (`public/`), with Playwright
end-to-end tests (`tests/`) and a GitHub Actions workflow (`.github/workflows/ci.yml`).

## Prerequisites (before the clock starts)

- Node.js 24 or later.
- A GitHub account only for the bonus. `npm run ci` runs the tests locally as the pipeline does.
- The dependencies and the Playwright browser, installed once (a few hundred MB):

```bash
npm ci
npx playwright install chromium
```

## Commands

| What | Command |
|---|---|
| Run the Control Center (dev) | `npm run dev`, then open http://localhost:3000 |
| Run it as shipped | `npm start` |
| End-to-end tests | `npm test` |
| One test | `npx playwright test -g "night notes"` |
| The tests as the pipeline runs them | `npm run ci` |
| Open the last HTML report | `npx playwright show-report` |
| Open a trace | `npx playwright show-trace <trace.zip>` |
| Record a test | `npx playwright codegen http://localhost:3000` |

## Where things are

| In the brief | Here |
|---|---|
| The Playwright config | `playwright.config.ts` |
| The town archive (another team's service) | `src/archive.ts` |
| The proud elf's tests | `tests/control-center.spec.ts` |

## Bonus: GitHub Actions

GitHub only runs workflows from `.github/workflows/` at the root of a repository, so this folder needs a repository of
its own. Create an empty one on your account, commit your work where you are, then push just this folder from the root of
the repository you work in:

```bash
git subtree push --prefix <path to this folder> https://github.com/<you>/<new repository>.git main
```

Open the **Actions** tab of the new repository: each push starts the pipeline. Commit, then run the same command after each
change.
