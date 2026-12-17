# Elf Payroll (C#)

**Requirements:** .NET SDK 10 (`dotnet --version`).

```
dotnet test
```

Run from this folder. It runs two test projects:

- `tests/ElfPayroll.Tests`, the golden master (`PayrollGoldenMasterTests`): what the four runs pay in an ordinary week, against
  `tests/ElfPayroll.Tests/payroll.approved.txt`. If it fails, the actual output is written next to it as
  `payroll.received.txt`: compare the two files. The union's rules apply only in Christmas week, so this file should never
  change.
- `tests/ElfPayroll.Acceptance`, the scenarios for the union: the Gherkin files of `Features/`, run by Reqnroll (on xUnit). The step definitions are in
  `PayrollSteps.cs`. A step with no definition fails as undefined, with a snippet to start from.

Only the scenarios: `dotnet test tests/ElfPayroll.Acceptance`.

---

**Prérequis :** SDK .NET 10 (`dotnet --version`).

```
dotnet test
```

À lancer depuis ce dossier. Deux projets de test :

- `tests/ElfPayroll.Tests`, le golden master (`PayrollGoldenMasterTests`) : ce que paient les quatre runs une semaine ordinaire, comparé à
  `tests/ElfPayroll.Tests/payroll.approved.txt`. S'il échoue, la sortie obtenue est écrite à côté dans
  `payroll.received.txt` : comparez les deux fichiers. Les règles du syndicat ne s'appliquent que la semaine de Noël, ce
  fichier ne doit donc pas changer.
- `tests/ElfPayroll.Acceptance`, les scénarios pour le syndicat : les fichiers Gherkin de `Features/`, exécutés par Reqnroll (sur xUnit). Les définitions
  d'étapes sont dans `PayrollSteps.cs`. Une étape sans définition échoue comme indéfinie, avec un extrait de code pour
  démarrer.

Seulement les scénarios : `dotnet test tests/ElfPayroll.Acceptance`.
