# Elf Payroll (Kotlin)

**Requirements:** JDK 21 or later (`java -version`). The Gradle wrapper downloads Gradle on first use.

```
./gradlew test
```

Run from this folder (`gradlew.bat test` on Windows). It runs two kinds of tests:

- `PayrollGoldenMasterTest`: what the four runs pay in an ordinary week, against `src/test/resources/payroll.approved.txt`.
  If it fails, the actual output is written next to it as `payroll.received.txt`: compare the two files. The union's
  rules apply only in Christmas week, so this file should never change.
- `acceptance.ChristmasWeekAcceptanceTest`: the scenarios for the union. It runs the Gherkin files of
  `src/test/resources/acceptance/` with Cucumber. The step definitions are in `acceptance/PayrollSteps.kt`. A step with no
  definition is reported as undefined, with a snippet to start from (written in Java: adapt it to Kotlin).

Only the scenarios: `./gradlew test --tests "*ChristmasWeekAcceptanceTest"`.

---

**Prérequis :** JDK 21 ou plus récent (`java -version`). Le wrapper Gradle télécharge Gradle au premier lancement.

```
./gradlew test
```

À lancer depuis ce dossier (`gradlew.bat test` sous Windows). Deux sortes de tests :

- `PayrollGoldenMasterTest` : ce que paient les quatre runs une semaine ordinaire, comparé à
  `src/test/resources/payroll.approved.txt`. S'il échoue, la sortie obtenue est écrite à côté dans `payroll.received.txt` :
  comparez les deux fichiers. Les règles du syndicat ne s'appliquent que la semaine de Noël, ce fichier ne doit donc pas
  changer.
- `acceptance.ChristmasWeekAcceptanceTest` : les scénarios pour le syndicat. Il exécute les fichiers Gherkin de
  `src/test/resources/acceptance/` avec Cucumber. Les définitions d'étapes sont dans `acceptance/PayrollSteps.kt`. Une étape
  sans définition est signalée comme indéfinie, avec un extrait de code pour démarrer (en Java : adaptez-le en Kotlin).

Seulement les scénarios : `./gradlew test --tests "*ChristmasWeekAcceptanceTest"`.
