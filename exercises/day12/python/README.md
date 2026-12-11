# Santa's Workshop Credit Bureau (Python)

**Requires / Nécessite:** Python 3.11+, pip

```shell
python -m venv .venv
```

macOS / Linux:

```shell
source .venv/bin/activate
```

Windows (PowerShell):

```powershell
.\.venv\Scripts\Activate.ps1
```

```shell
python -m pip install -e ".[dev]"
python -m pytest
```

One test / Un seul test:

```shell
python -m pytest tests/test_credit_bureau.py::test_should_approve_when_elf_has_good_record
```

- Code: [`credit_bureau.py`](src/credit_bureau.py)
- Tests: [`test_credit_bureau.py`](tests/test_credit_bureau.py)
- Brief identifiers / Identifiants de l'énoncé: `evaluate`, `years_of_service`, `approved_budget`, `AllocationResult.REJECTED`.
