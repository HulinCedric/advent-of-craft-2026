# The Last Litre (Kotlin)

**Requirements:** JDK 21 or later (`java -version`). The Gradle wrapper downloads Gradle on first use.

From this folder (`gradlew.bat` instead of `./gradlew` on Windows):

```bash
./gradlew test                         # example tests and properties (Kotest)
./gradlew -q run                       # tonight's network, then 10,000 simulated winter nights
./gradlew -q run --args="100000"       # a longer winter
```

One test class: `./gradlew test --tests "town.xmas.water.WaterAgreementProperties"`.

- Your properties go in `src/test/kotlin/town/xmas/water/WaterAgreementProperties.kt`. The generators are ready in
  `Generators.kt`: pass `reservoirs`, `proposals` or `networks` to `checkAll`, which hands the values to your lambda.
  `checkAll` takes up to a dozen generators, the same one twice if you need it.
- When a property fails, Kotest prints each argument, shrunk, with the original next to it (`shrunk from …`): the
  shrunk one is a small input that still breaks the rule. Start from that one. The next run replays that same seed
  until the property passes; to pin it, pass the seed Kotest printed: `checkAll(PropTestConfig(seed = …), …)`.
- Keep the signatures of `Distribution.distribute(Int, List<AllocationProposal>)` and
  `ChristmasTown.night(WaterNetwork)`: the simulator calls the first one. The simulator itself
  (`src/main/kotlin/town/xmas/water/simulation/`) is not part of the exercise.
- Kotest property testing: https://kotest.io/docs/proptest/property-based-testing.html

---

**Prérequis :** JDK 21 ou plus récent (`java -version`). Le wrapper Gradle télécharge Gradle au premier lancement.

Depuis ce dossier (`gradlew.bat` au lieu de `./gradlew` sous Windows) :

```bash
./gradlew test                         # tests par exemples et propriétés (Kotest)
./gradlew -q run                       # le réseau de cette nuit, puis 10 000 nuits d'hiver simulées
./gradlew -q run --args="100000"       # un hiver plus long
```

Une seule classe de tests : `./gradlew test --tests "town.xmas.water.WaterAgreementProperties"`.

- Vos propriétés vont dans `src/test/kotlin/town/xmas/water/WaterAgreementProperties.kt`. Les générateurs sont prêts
  dans `Generators.kt` : passez `reservoirs`, `proposals` ou `networks` à `checkAll`, qui donne les valeurs à votre
  lambda. `checkAll` accepte jusqu'à une douzaine de générateurs, deux fois le même si besoin.
- Quand une propriété échoue, Kotest affiche chaque argument réduit, avec l'original à côté (`shrunk from …`) :
  l'argument réduit est une petite entrée qui casse encore la règle. Partez de celle-là. Le lancement suivant rejoue la
  même graine jusqu'à ce que la propriété passe ; pour la fixer, passez la graine affichée par Kotest :
  `checkAll(PropTestConfig(seed = …), …)`.
- Gardez les signatures de `Distribution.distribute(Int, List<AllocationProposal>)` et de
  `ChristmasTown.night(WaterNetwork)` : le simulateur appelle la première. Le simulateur lui-même
  (`src/main/kotlin/town/xmas/water/simulation/`) ne fait pas partie de l'exercice.
- Kotest et les propriétés : https://kotest.io/docs/proptest/property-based-testing.html
