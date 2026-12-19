# Chimney Registry (Python)

**Requirements:** Python 3.11+ (`python --version`). SQLite comes with Python (`sqlite3`): nothing to install
besides pytest.

```
python -m venv .venv
source .venv/bin/activate                  # Windows: .venv\Scripts\activate
pip install -e ".[dev]"

python registry.py seed                    # rebuild last night's registry and tonight's routes in data/
python registry.py verify                  # replay tonight's sleigh routes
python registry.py tidy --dry-run          # what the rules in tidy-rules.sql would remove
python registry.py tidy                    # apply them (soft delete, prints the run id)
python registry.py undo [<run>]            # bring back the rows of one tidy (default: the latest)
python registry.py verify --restore-check  # routes, and can last night's registry be brought back?
pytest                                     # Alberon's judge, on a fresh registry
```

Run from this folder (the one with `tidy-rules.sql`): the CLI reads `tidy-rules.sql` and writes `data/` in the
folder you run it from. `seed` overwrites `data/` (git-ignored): run it again whenever you want last night's registry
back. The registry is `data/registry.db` (table `chimney`), the routes are `data/routes.db` (table `stop`).
Any SQLite client opens them.

| In the brief | Here |
|---|---|
| tidy rules | `tidy-rules.sql` |
| the `tidy` command | `chimney_registry/tidy.py` |
| the `verify` command | `chimney_registry/verify.py` |
| Alberon's judge | `tests/test_judge.py` |

---

**Prérequis :** Python 3.11+ (`python --version`). SQLite est fourni avec Python (`sqlite3`) : rien à installer à part
pytest.

```
python -m venv .venv
source .venv/bin/activate                  # Windows : .venv\Scripts\activate
pip install -e ".[dev]"

python registry.py seed                    # reconstruit le registre de la nuit dernière et les tournées de ce soir dans data/
python registry.py verify                  # rejoue les tournées du traîneau de ce soir
python registry.py tidy --dry-run          # ce que les règles de tidy-rules.sql supprimeraient
python registry.py tidy                    # les appliquer (suppression logique, affiche l'id du passage)
python registry.py undo [<run>]            # ramène les lignes d'un passage (par défaut : le dernier)
python registry.py verify --restore-check  # les tournées, et peut-on retrouver le registre de la nuit dernière ?
pytest                                     # le juge d'Alberon, sur un registre neuf
```

À lancer depuis ce dossier (celui qui contient `tidy-rules.sql`) : la CLI lit `tidy-rules.sql` et écrit `data/` dans
le dossier d'où vous la lancez. `seed` écrase `data/` (ignoré par git) : relancez-le dès que vous voulez retrouver le
registre de la nuit dernière. Le registre est `data/registry.db` (table `chimney`), les tournées `data/routes.db`
(table `stop`). N'importe quel client SQLite les ouvre.

| Dans l'énoncé | Ici |
|---|---|
| règles de ménage | `tidy-rules.sql` |
| la commande `tidy` | `chimney_registry/tidy.py` |
| la commande `verify` | `chimney_registry/verify.py` |
| le juge d'Alberon | `tests/test_judge.py` |
