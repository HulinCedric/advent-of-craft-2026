# The Last Litre (Rust)

**Requirements:** Rust stable, edition 2024 (`cargo --version`).

From this folder:

```bash
cargo test                        # example tests and properties (proptest)
cargo run                         # tonight's network, then 10,000 simulated winter nights
cargo run --release -- 100000     # a longer winter
```

One test file: `cargo test --test water_agreement_properties`.

- Your properties go in `tests/water_agreement_properties.rs`, inside the `proptest!` block. The strategies are ready
  in `tests/generators/mod.rs`: write `reservoir_litres in reservoirs()`, `proposals in proposals()` or
  `network in networks()` as the test's parameters (`priorities()` too). The same strategy can appear twice.
- When a property fails, proptest prints the **minimal failing input** after shrinking it: a small input that still
  breaks the rule. Start from that one. proptest saves it in `tests/water_agreement_properties.proptest-regressions`
  and replays it first on the next run, until the property passes.
- Keep the signatures of `distribute(reservoir_litres, proposals)` and `ChristmasTown::night(&network)`: the simulator
  calls the first one. The simulator itself (`src/simulation/`) is not part of the exercise.
- proptest documentation: https://proptest-rs.github.io/proptest/

---

**Prérequis :** Rust stable, édition 2024 (`cargo --version`).

Depuis ce dossier :

```bash
cargo test                        # tests par exemples et propriétés (proptest)
cargo run                         # le réseau de cette nuit, puis 10 000 nuits d'hiver simulées
cargo run --release -- 100000     # un hiver plus long
```

Un seul fichier de tests : `cargo test --test water_agreement_properties`.

- Vos propriétés vont dans `tests/water_agreement_properties.rs`, dans le bloc `proptest!`. Les stratégies sont prêtes
  dans `tests/generators/mod.rs` : écrivez `reservoir_litres in reservoirs()`, `proposals in proposals()` ou
  `network in networks()` comme paramètres du test (`priorities()` aussi). La même stratégie peut apparaître deux
  fois.
- Quand une propriété échoue, proptest affiche l'entrée minimale en échec (**minimal failing input**) après l'avoir
  réduite : une petite entrée qui casse encore la règle. Partez de celle-là. proptest l'enregistre dans
  `tests/water_agreement_properties.proptest-regressions` et la rejoue en premier au lancement suivant, jusqu'à ce que
  la propriété passe.
- Gardez les signatures de `distribute(reservoir_litres, proposals)` et de `ChristmasTown::night(&network)` : le
  simulateur appelle la première. Le simulateur lui-même (`src/simulation/`) ne fait pas partie de l'exercice.
- Documentation de proptest : https://proptest-rs.github.io/proptest/
