# The Control Center (Python)

The Control Center dashboard: a small Flask server (`src/control_center/`) serving a plain JS front (`public/`), with
Playwright end-to-end tests (`tests/`) and a GitHub Actions workflow (`.github/workflows/ci.yml`).

## Prerequisites (before the clock starts)

- Python 3.12 or later and [uv](https://docs.astral.sh/uv/).
- A GitHub account only for the bonus. `uv run scripts/ci.py` runs the tests locally as the pipeline does.
- The dependencies and the Playwright browser, installed once (a few hundred MB):

```bash
uv sync
uv run playwright install chromium
```

## Commands

| What | Command |
|---|---|
| Run the Control Center (dev) | `uv run control-center --dev`, then open http://localhost:3000 |
| Run it as shipped | `uv run control-center` |
| End-to-end tests | `uv run pytest` |
| One test | `uv run pytest -k night_notes` |
| The tests as the pipeline runs them | `uv run scripts/ci.py` |
| Open a trace | `uv run playwright show-trace <trace.zip>` |
| Record a test | `uv run playwright codegen http://localhost:3000` |

## Where things are

| In the brief | Here |
|---|---|
| The Playwright config | the `addopts` line of `pyproject.toml` |
| The town archive (another team's service) | `src/control_center/archive.py` |
| The proud elf's tests | `tests/test_control_center.py` |
| The traces, when Playwright keeps them | `test-results/` |

<details><summary>Stuck on Hint 3 in Python?</summary>

Playwright for Python runs a `page.route` handler on the test's own thread: sleeping in it slows every request, not one.
Keep the `Route` you want to slow down, and call `continue_()` on it later.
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
