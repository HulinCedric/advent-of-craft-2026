# Elf Payroll (TypeScript)

**Requirements:** Node.js 20 or later (`node -v`).

```
npm install
npm test
```

Run from this folder. It runs two kinds of tests:

- `test/payrollGoldenMaster.test.ts` (vitest): what the four runs pay in an ordinary week, against
  `test/payroll.approved.txt`. If it fails, the actual output is written next to it as `payroll.received.txt`: compare the
  two files. The union's rules apply only in Christmas week, so this file should never change.
- The scenarios for the union: the Gherkin files of `acceptance/`, run by Cucumber-js. The step definitions are in
  `acceptance/payrollSteps.ts`. A step with no definition is reported as undefined, with a snippet to start from.

Only the scenarios: `npm run acceptance`.

---

**Prérequis :** Node.js 20 ou plus récent (`node -v`).

```
npm install
npm test
```

À lancer depuis ce dossier. Deux sortes de tests :

- `test/payrollGoldenMaster.test.ts` (vitest) : ce que paient les quatre runs une semaine ordinaire, comparé à
  `test/payroll.approved.txt`. S'il échoue, la sortie obtenue est écrite à côté dans `payroll.received.txt` : comparez les
  deux fichiers. Les règles du syndicat ne s'appliquent que la semaine de Noël, ce fichier ne doit donc pas changer.
- Les scénarios pour le syndicat : les fichiers Gherkin de `acceptance/`, exécutés par Cucumber-js. Les définitions
  d'étapes sont dans `acceptance/payrollSteps.ts`. Une étape sans définition est signalée comme indéfinie, avec un extrait
  de code pour démarrer.

Seulement les scénarios : `npm run acceptance`.
