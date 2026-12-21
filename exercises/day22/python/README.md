# The Last Litre (Python)

**Requirements:** Python 3.11+ (`python --version`).

From this folder:

```bash
python -m venv .venv
source .venv/bin/activate       # Windows: .venv\Scripts\activate
pip install -e ".[dev]"
pytest                                                        # example tests and properties (Hypothesis)
python -m water_network.simulation.winter_simulation          # tonight's network, then 10,000 simulated winter nights
python -m water_network.simulation.winter_simulation 100000   # a longer winter
```

One test file: `pytest tests/test_water_agreement_properties.py`.

- Your properties go in `tests/test_water_agreement_properties.py`. The strategies are ready in `tests/generators.py`:
  pass `reservoirs`, `proposals` or `networks` to `@given`, and the test receives one value of each, in that order.
  The same strategy can appear twice.
- When a property fails, Hypothesis prints the **Failing test case** after shrinking it: a small input that still
  breaks the rule. Start from that one. Hypothesis keeps it in `.hypothesis/` and replays it first on the next run,
  until the property passes.
- Keep the signatures of `distribute(reservoir_litres, proposals)` and `ChristmasTown.night(network)`: the simulator
  calls the first one. The simulator itself (`src/water_network/simulation/`) is not part of the exercise.
- Hypothesis documentation: https://hypothesis.readthedocs.io/

---

**Prérequis :** Python 3.11+ (`python --version`).

Depuis ce dossier :

```bash
python -m venv .venv
source .venv/bin/activate       # Windows : .venv\Scripts\activate
pip install -e ".[dev]"
pytest                                                        # tests par exemples et propriétés (Hypothesis)
python -m water_network.simulation.winter_simulation          # le réseau de cette nuit, puis 10 000 nuits d'hiver simulées
python -m water_network.simulation.winter_simulation 100000   # un hiver plus long
```

Un seul fichier de tests : `pytest tests/test_water_agreement_properties.py`.

- Vos propriétés vont dans `tests/test_water_agreement_properties.py`. Les stratégies sont prêtes dans
  `tests/generators.py` : passez `reservoirs`, `proposals` ou `networks` à `@given`, et le test reçoit une valeur de
  chacune, dans cet ordre. La même stratégie peut apparaître deux fois.
- Quand une propriété échoue, Hypothesis affiche le cas en échec (**Failing test case**) après l'avoir réduit : une
  petite entrée qui casse encore la règle. Partez de celle-là. Hypothesis la garde dans `.hypothesis/` et la rejoue en
  premier au lancement suivant, jusqu'à ce que la propriété passe.
- Gardez les signatures de `distribute(reservoir_litres, proposals)` et de `ChristmasTown.night(network)` : le
  simulateur appelle la première. Le simulateur lui-même (`src/water_network/simulation/`) ne fait pas partie de
  l'exercice.
- Documentation d'Hypothesis : https://hypothesis.readthedocs.io/
