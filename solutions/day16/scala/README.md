# Elf Payroll (Scala)

**Requirements:** JDK 21+ and sbt (the project pins sbt 2.1.1).

```
sbt test
```

Run from this folder. It runs two kinds of tests:

- `PayrollGoldenMasterSuite` (munit): what the four runs pay in an ordinary week, against
  `src/test/resources/payroll.approved.txt`. If it fails, the actual output is written next to it as
  `payroll.received.txt`: compare the two files. The union's rules apply only in Christmas week, so this file should never
  change.
- `acceptance.ChristmasWeekAcceptanceTest`: the scenarios for the union. It runs the Gherkin files of
  `src/test/resources/acceptance/` with cucumber-scala. The step definitions are in `acceptance/PayrollSteps.scala`. A
  step with no definition is reported as undefined, with a snippet to start from.

Only the scenarios: `sbt "testOnly *ChristmasWeekAcceptanceTest"`.

---

**Prérequis :** JDK 21+ et sbt (le projet fixe sbt 2.1.1).

```
sbt test
```

À lancer depuis ce dossier. Deux sortes de tests :

- `PayrollGoldenMasterSuite` (munit) : ce que paient les quatre runs une semaine ordinaire, comparé à
  `src/test/resources/payroll.approved.txt`. S'il échoue, la sortie obtenue est écrite à côté dans `payroll.received.txt` :
  comparez les deux fichiers. Les règles du syndicat ne s'appliquent que la semaine de Noël, ce fichier ne doit donc pas
  changer.
- `acceptance.ChristmasWeekAcceptanceTest` : les scénarios pour le syndicat. Il exécute les fichiers Gherkin de
  `src/test/resources/acceptance/` avec cucumber-scala. Les définitions d'étapes sont dans
  `acceptance/PayrollSteps.scala`. Une étape sans définition est signalée comme indéfinie, avec un extrait de code pour
  démarrer.

Seulement les scénarios : `sbt "testOnly *ChristmasWeekAcceptanceTest"`.
