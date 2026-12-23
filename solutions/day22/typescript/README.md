# The Last Litre (TypeScript)

**Requirements:** Node.js 22 or later (`node --version`).

From this folder:

```bash
npm install
npm test                          # example tests and properties (fast-check on vitest)
npm run simulate                  # tonight's network, then 10,000 simulated winter nights
npm run simulate -- 100000        # a longer winter
```

One test file: `npx vitest run test/waterAgreementProperties.test.ts`.

- Your properties go in `test/waterAgreementProperties.test.ts`, written with `test.prop([...])` from
  `@fast-check/vitest`. The generators are ready in `test/generators.ts`: list `reservoirs`, `proposals` or `networks`
  in the array, and the test receives one value of each, in that order. The same generator can appear twice.
- When a property fails, fast-check prints the **Counterexample** after shrinking it (`Shrunk N time(s)`): a small
  input that still breaks the rule. Start from that one. The next run draws new inputs; to replay the same failure,
  copy the `seed` and `path` it printed into the options: `test.prop([...], { seed: …, path: "…" })`.
- Keep the signatures of `distribute(reservoirLitres, proposals)` and `ChristmasTown.night(network)`: the simulator
  calls the first one. The simulator itself (`src/simulation/`) is not part of the exercise.
- fast-check documentation: https://fast-check.dev/

---

**Prérequis :** Node.js 22 ou plus récent (`node --version`).

Depuis ce dossier :

```bash
npm install
npm test                          # tests par exemples et propriétés (fast-check sur vitest)
npm run simulate                  # le réseau de cette nuit, puis 10 000 nuits d'hiver simulées
npm run simulate -- 100000        # un hiver plus long
```

Un seul fichier de tests : `npx vitest run test/waterAgreementProperties.test.ts`.

- Vos propriétés vont dans `test/waterAgreementProperties.test.ts`, écrites avec `test.prop([...])` de
  `@fast-check/vitest`. Les générateurs sont prêts dans `test/generators.ts` : listez `reservoirs`, `proposals` ou
  `networks` dans le tableau, et le test reçoit une valeur de chacun, dans cet ordre. Le même générateur peut
  apparaître deux fois.
- Quand une propriété échoue, fast-check affiche le contre-exemple (**Counterexample**) après l'avoir réduit
  (`Shrunk N time(s)`) : une petite entrée qui casse encore la règle. Partez de celle-là. Le lancement suivant tire de
  nouvelles entrées ; pour rejouer le même échec, copiez la `seed` et le `path` affichés dans les options :
  `test.prop([...], { seed: …, path: "…" })`.
- Gardez les signatures de `distribute(reservoirLitres, proposals)` et de `ChristmasTown.night(network)` : le
  simulateur appelle la première. Le simulateur lui-même (`src/simulation/`) ne fait pas partie de l'exercice.
- Documentation de fast-check : https://fast-check.dev/
