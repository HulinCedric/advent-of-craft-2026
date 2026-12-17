# Elf Payroll (Rust)

**Requirements:** Rust stable, edition 2024 (`cargo --version`).

```
cargo test
```

Run from this folder. It runs two kinds of tests:

- `tests/payroll_golden_master.rs`: what the four runs pay in an ordinary week, against `tests/payroll.approved.txt`.
  If it fails, the actual output is written next to it as `payroll.received.txt`: compare the two files. The union's
  rules apply only in Christmas week, so this file should never change.
- `tests/christmas_week.rs`: the scenarios for the union. It runs the Gherkin files of `tests/acceptance/` with the
  `cucumber` crate and holds the step definitions. A step with no definition is reported as skipped, and the run fails.

Only the scenarios: `cargo test --test christmas_week`.

---

**Prérequis :** Rust stable, édition 2024 (`cargo --version`).

```
cargo test
```

À lancer depuis ce dossier. Deux sortes de tests :

- `tests/payroll_golden_master.rs` : ce que paient les quatre runs une semaine ordinaire, comparé à
  `tests/payroll.approved.txt`. S'il échoue, la sortie obtenue est écrite à côté dans `payroll.received.txt` : comparez
  les deux fichiers. Les règles du syndicat ne s'appliquent que la semaine de Noël, ce fichier ne doit donc pas changer.
- `tests/christmas_week.rs` : les scénarios pour le syndicat. Il exécute les fichiers Gherkin de `tests/acceptance/` avec
  la crate `cucumber` et contient les définitions d'étapes. Une étape sans définition est signalée comme ignorée, et
  l'exécution échoue.

Seulement les scénarios : `cargo test --test christmas_week`.
