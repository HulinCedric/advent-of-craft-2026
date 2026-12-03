# Java — Mesurer la performance du rapport des stations

**Prérequis :** JDK 21+ (`java -version`) et Maven 3.9+ (`mvn -v`).

Depuis ce dossier, lancez les tests :

```bash
mvn test
```

## Mesurer la baseline

Lancez les trois volumes en mode Debug-equivalent Maven :

```bash
mvn -q compile exec:java -Dexec.mainClass=town.xmas.water.MeasureBaseline -Dexec.args=10
mvn -q compile exec:java -Dexec.mainClass=town.xmas.water.MeasureBaseline -Dexec.args=100
mvn -q compile exec:java -Dexec.mainClass=town.xmas.water.MeasureBaseline -Dexec.args=1000
```

Chaque exécution produit dix durées, leur médiane et les compteurs du repository.
Conservez les trois sorties avant toute modification.

## Vérifier après la correction

Relancez les mêmes commandes. Pour chaque rapport, attendez :

- `GetAllCalls: 1`
- `Single measurement calls: 0`
- `Batch measurement calls: 1`

## Benchmark optionnel

Pour une comparaison plus stable avec JMH :

```bash
mvn -q compile exec:java -Dexec.mainClass=town.xmas.water.JmhBenchmark
```

JMH couvre 10, 100 et 1 000 stations.
