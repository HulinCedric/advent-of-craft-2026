# Elf Payroll (Java)

**Requirements:** JDK 21+ (`java -version`), Maven 3.9+ (`mvn -v`).

```
mvn test
```

Run from this folder. It runs two kinds of tests:

- `PayrollGoldenMasterTest`: what the four runs pay in an ordinary week, against `src/test/resources/payroll.approved.txt`.
  If it fails, the actual output is written next to it as `payroll.received.txt`: compare the two files. The union's
  rules apply only in Christmas week, so this file should never change.
- `acceptance.ChristmasWeekAcceptanceTest`: the scenarios for the union. It runs the Gherkin files of `src/test/resources/acceptance/` with Cucumber. The step definitions
  are in `acceptance/PayrollSteps`. A step with no definition is reported as undefined, with a snippet to start from.

Only the scenarios: `mvn test -Dtest=ChristmasWeekAcceptanceTest`.

---

**Prérequis :** JDK 21+ (`java -version`), Maven 3.9+ (`mvn -v`).

```
mvn test
```

À lancer depuis ce dossier. Deux sortes de tests :

- `PayrollGoldenMasterTest` : ce que paient les quatre runs une semaine ordinaire, comparé à
  `src/test/resources/payroll.approved.txt`. S'il échoue, la sortie obtenue est écrite à côté dans `payroll.received.txt` :
  comparez les deux fichiers. Les règles du syndicat ne s'appliquent que la semaine de Noël, ce fichier ne doit donc pas
  changer.
- `acceptance.ChristmasWeekAcceptanceTest` : les scénarios pour le syndicat. Il exécute les fichiers Gherkin de `src/test/resources/acceptance/` avec Cucumber. Les définitions
  d'étapes sont dans `acceptance/PayrollSteps`. Une étape sans définition est signalée comme indéfinie, avec un extrait de code pour
  démarrer.

Seulement les scénarios : `mvn test -Dtest=ChristmasWeekAcceptanceTest`.
