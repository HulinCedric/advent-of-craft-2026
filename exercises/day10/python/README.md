# Sleigh Dispatch (Python)

**Requires:** Python 3.11+

Create a virtual environment and install the project with its tools (pytest, pytest-cov, mutmut):

```bash
python -m venv .venv
source .venv/bin/activate        # Windows: .venv\Scripts\activate
pip install -e ".[dev]"
```

Run the tests:

```bash
pytest
```

Tests and the coverage report:

```bash
pytest --cov=sleigh_dispatch --cov-report=term-missing
```

Undo a change to the dispatcher (`git diff src` should be empty when you are done):

```bash
git checkout -- src
```

A small commit of your test changes each time you think you have killed a mutant gives you a checkpoint to come back to.

The mutation report (mutmut). `mutmut results` lists the survivors by name, `mutmut show <name>` shows the change:

```bash
mutmut run
mutmut results
mutmut show <name>
```

The dispatcher lives in `src/sleigh_dispatch/dispatcher.py`, its tests in `tests/test_dispatcher.py` (pytest,
`unittest.mock`).
