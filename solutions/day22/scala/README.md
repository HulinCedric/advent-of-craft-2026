# The Last Litre (Scala)

**Requirements:** JDK 21 or later (`java -version`) and sbt (`sbt --version`).

From this folder:

```bash
sbt test                  # example tests and properties (ScalaCheck on munit)
sbt run                   # tonight's network, then 10,000 simulated winter nights
sbt "run 100000"          # a longer winter
```

One test suite: `sbt "testOnly town.xmas.water.WaterAgreementProperties"`.

- Your properties go in `src/test/scala/town/xmas/water/WaterAgreementProperties.scala`. The generators are ready in
  `Generators.scala`, mixed into the suite: pass `reservoirs`, `proposals` or `networks` to `forAll`
  (`priorities` too), and the function receives one value of each, in that order. The same generator can appear
  twice.
- When a property fails, ScalaCheck prints each argument shrunk (`ARG_0`, `ARG_1`…) next to the original one
  (`ARG_0_ORIGINAL`…): the shrunk one is a small input that still breaks the rule. Start from that one. The next run
  draws new inputs; to replay the same failure, paste the line munit printed into the suite:
  `override def scalaCheckInitialSeed = "…"`.
- Keep the signatures of `Distribution.distribute(Int, List[AllocationProposal])` and
  `ChristmasTown.night(WaterNetwork)`: the simulator calls the first one. The simulator itself
  (`src/main/scala/town/xmas/water/simulation/`) is not part of the exercise.
- ScalaCheck documentation: https://scalacheck.org/

---

**Prérequis :** JDK 21 ou plus récent (`java -version`) et sbt (`sbt --version`).

Depuis ce dossier :

```bash
sbt test                  # tests par exemples et propriétés (ScalaCheck sur munit)
sbt run                   # le réseau de cette nuit, puis 10 000 nuits d'hiver simulées
sbt "run 100000"          # un hiver plus long
```

Une seule suite de tests : `sbt "testOnly town.xmas.water.WaterAgreementProperties"`.

- Vos propriétés vont dans `src/test/scala/town/xmas/water/WaterAgreementProperties.scala`. Les générateurs sont
  prêts dans `Generators.scala`, mélangé à la suite : passez `reservoirs`, `proposals` ou `networks` à `forAll`
  (`priorities` aussi), et la fonction reçoit une valeur de chacun, dans cet ordre. Le même générateur peut
  apparaître deux fois.
- Quand une propriété échoue, ScalaCheck affiche chaque argument réduit (`ARG_0`, `ARG_1`…) à côté de l'original
  (`ARG_0_ORIGINAL`…) : l'argument réduit est une petite entrée qui casse encore la règle. Partez de celle-là. Le
  lancement suivant tire de nouvelles entrées ; pour rejouer le même échec, collez dans la suite la ligne affichée par
  munit : `override def scalaCheckInitialSeed = "…"`.
- Gardez les signatures de `Distribution.distribute(Int, List[AllocationProposal])` et de
  `ChristmasTown.night(WaterNetwork)` : le simulateur appelle la première. Le simulateur lui-même
  (`src/main/scala/town/xmas/water/simulation/`) ne fait pas partie de l'exercice.
- Documentation de ScalaCheck : https://scalacheck.org/
