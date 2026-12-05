# Réseau d'eau — solution Python

Pour chaque taille, la baseline doit afficher un chargement de la liste des stations, zéro appel unitaire et un appel groupé.

Depuis ce dossier, avec Python 3.12 ou plus récent et `uv` :

```shell
uv sync --locked
uv run pytest
uv run python measure_baseline.py 10
uv run python measure_baseline.py 100
uv run python measure_baseline.py 1000
uv run python benchmark.py
```

`water_network/service.py` contient `get_health_report`. La baseline affiche la médiane de dix rapports avec 2 ms de latence par accès. Les compteurs concernent le dernier rapport : `Repository calls` compte les appels à `get_all`, les deux lignes suivantes les appels unitaires et groupés.

Le benchmark optionnel compare les trois tailles sans latence artificielle. `timeit` mesure la durée par rapport ; `tracemalloc` mesure séparément le pic de mémoire Python d'un rapport, en octets.
