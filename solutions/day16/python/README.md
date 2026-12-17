# Elf Payroll (Python)

**Requirements:** Python 3.11+ (`python --version`).

```
python -m venv .venv
source .venv/bin/activate       # Windows: .venv\Scripts\activate
pip install -e ".[dev]"
pytest
```

Run from this folder. It runs two kinds of tests:

- `tests/test_payroll_golden_master.py`: what the four runs pay in an ordinary week, against
  `tests/payroll.approved.txt`. If it fails, the actual output is written next to it as `payroll.received.txt`: compare
  the two files. The union's rules apply only in Christmas week, so this file should never change.
- `tests/acceptance/test_christmas_week.py`: the scenarios for the union. It binds the Gherkin file
  `tests/acceptance/christmas-week.feature` with pytest-bdd and holds the step definitions. A step with no definition
  fails its scenario (`StepDefinitionNotFoundError`); `pytest --generate-missing --feature tests/acceptance` prints the
  code to start from.

Only the scenarios: `pytest tests/acceptance`.

---

**Prérequis :** Python 3.11+ (`python --version`).

```
python -m venv .venv
source .venv/bin/activate       # Windows : .venv\Scripts\activate
pip install -e ".[dev]"
pytest
```

À lancer depuis ce dossier. Deux sortes de tests :

- `tests/test_payroll_golden_master.py` : ce que paient les quatre runs une semaine ordinaire, comparé à
  `tests/payroll.approved.txt`. S'il échoue, la sortie obtenue est écrite à côté dans `payroll.received.txt` : comparez
  les deux fichiers. Les règles du syndicat ne s'appliquent que la semaine de Noël, ce fichier ne doit donc pas changer.
- `tests/acceptance/test_christmas_week.py` : les scénarios pour le syndicat. Il relie le fichier Gherkin
  `tests/acceptance/christmas-week.feature` avec pytest-bdd et contient les définitions d'étapes. Une étape sans
  définition fait échouer son scénario (`StepDefinitionNotFoundError`) ; `pytest --generate-missing --feature
  tests/acceptance` affiche le code pour démarrer.

Seulement les scénarios : `pytest tests/acceptance`.
