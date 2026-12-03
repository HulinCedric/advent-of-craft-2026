# Réseau d'eau — Kotlin

Depuis ce dossier, avec un JDK 21 ou plus récent (sur Windows, remplacer `./gradlew` par `.\gradlew.bat`) :

```shell
./gradlew test
./gradlew run --args=10
./gradlew run --args=100
./gradlew run --args=1000
./gradlew benchmark
```

`StationHealthService.getHealthReport()` construit le rapport. `run` affiche la médiane de dix exécutions avec 2 ms de latence par accès et les compteurs d'un seul rapport. `Repository calls` correspond à `getAllCalls`. Les octets alloués sur le thread courant sont affichés si la JVM fournit ce compteur.

Le benchmark JMH optionnel compare les trois tailles sans latence artificielle ; `gc.alloc.rate.norm` indique les octets alloués par rapport.
