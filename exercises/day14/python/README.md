# Reindeer Scheduling (Python)

**Requirements:** Python 3.11+ (`python --version`).

```
python -m pip install -e ".[dev]"
python -m pytest
python -m reindeer_scheduling
```

Run from this folder. `python -m reindeer_scheduling` prints tonight's sleigh formation. `python -m pytest` runs every test, including the golden
master `tests/test_formation_golden_master.py`: it runs `main()` in `reindeer_scheduling/__main__.py` and compares what it prints with `tests/formation.approved.txt`. If it fails, the
actual output is written next to it as `formation.received.txt`: compare the two files.

## What the scheduler does

You give it a team of reindeer (a name, a speed in mph, fit for duty or not) and it returns the sleigh formation, from
position 1 to the last one:

- Rudolph always leads, even when another reindeer is faster.
- The others follow, fastest first.
- Unfit reindeer stay in the stable: they are not in the formation.
- A team has 2 to 9 reindeer, and at least 2 of them must be fit. Otherwise there is no formation, only the reason why.

`ReindeerSchedulerService().schedule_team(...)` schedules a given team, `schedule_standard_team()` the nine reindeer of Christmas Eve.
`main()` in `reindeer_scheduling/__main__.py` prints the standard formation.

---

**Prérequis :** Python 3.11+ (`python --version`).

```
python -m pip install -e ".[dev]"
python -m pytest
python -m reindeer_scheduling
```

À lancer depuis ce dossier. `python -m reindeer_scheduling` affiche la formation du traîneau de ce soir. `python -m pytest` lance tous les tests,
dont le golden master `tests/test_formation_golden_master.py` : il exécute `main()` de `reindeer_scheduling/__main__.py` et compare ce qu'il affiche avec `tests/formation.approved.txt`. S'il
échoue, la sortie obtenue est écrite à côté dans `formation.received.txt` : comparez les deux fichiers.

## Ce que fait le planificateur

Vous lui donnez une équipe de rennes (un nom, une vitesse en mph, apte au service ou non) et il rend la formation du
traîneau, de la position 1 à la dernière :

- Rudolph mène toujours, même quand un autre renne est plus rapide.
- Les autres suivent, du plus rapide au plus lent.
- Les rennes inaptes restent à l'écurie : ils ne sont pas dans la formation.
- Une équipe compte de 2 à 9 rennes, dont au moins 2 aptes. Sinon il n'y a pas de formation, seulement la raison.

`ReindeerSchedulerService().schedule_team(...)` planifie une équipe donnée, `schedule_standard_team()` les neuf rennes du soir de Noël.
`main()` de `reindeer_scheduling/__main__.py` affiche la formation standard.
