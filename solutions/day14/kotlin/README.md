# Reindeer Scheduling (Kotlin)

**Requirements:** JDK 21+ (`java -version`). The Gradle wrapper downloads Gradle.

```
./gradlew test
./gradlew run -q
```

Run from this folder. `./gradlew run -q` prints tonight's sleigh formation. `./gradlew test` runs every test, including the golden
master `FormationGoldenMasterTest`: it runs `main()` in `Main.kt` and compares what it prints with `src/test/resources/formation.approved.txt`. If it fails, the
actual output is written next to it as `formation.received.txt`: compare the two files.

## What the scheduler does

You give it a team of reindeer (a name, a speed in mph, fit for duty or not) and it returns the sleigh formation, from
position 1 to the last one:

- Rudolph always leads, even when another reindeer is faster.
- The others follow, fastest first.
- Unfit reindeer stay in the stable: they are not in the formation.
- A team has 2 to 9 reindeer, and at least 2 of them must be fit. Otherwise there is no formation, only the reason why.

`ReindeerScheduler.formation(team)` returns the formation and throws `IllegalArgumentException` when there is none. `ReindeerScheduler.STANDARD_TEAM` holds the nine reindeer of
Christmas Eve, and `main()` in `Main.kt` prints their formation.

---

**Prérequis :** JDK 21+ (`java -version`). Le wrapper Gradle télécharge Gradle.

```
./gradlew test
./gradlew run -q
```

À lancer depuis ce dossier. `./gradlew run -q` affiche la formation du traîneau de ce soir. `./gradlew test` lance tous les tests,
dont le golden master `FormationGoldenMasterTest` : il exécute `main()` de `Main.kt` et compare ce qu'il affiche avec `src/test/resources/formation.approved.txt`. S'il
échoue, la sortie obtenue est écrite à côté dans `formation.received.txt` : comparez les deux fichiers.

## Ce que fait le planificateur

Vous lui donnez une équipe de rennes (un nom, une vitesse en mph, apte au service ou non) et il rend la formation du
traîneau, de la position 1 à la dernière :

- Rudolph mène toujours, même quand un autre renne est plus rapide.
- Les autres suivent, du plus rapide au plus lent.
- Les rennes inaptes restent à l'écurie : ils ne sont pas dans la formation.
- Une équipe compte de 2 à 9 rennes, dont au moins 2 aptes. Sinon il n'y a pas de formation, seulement la raison.

`ReindeerScheduler.formation(team)` rend la formation et lève `IllegalArgumentException` avec la raison quand il n'y en a pas. `ReindeerScheduler.STANDARD_TEAM` contient
les neuf rennes du soir de Noël, et `main()` de `Main.kt` affiche leur formation.
