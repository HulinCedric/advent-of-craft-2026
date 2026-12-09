![Jour 10 : Les changements que personne n'a vus](img/card-fr.webp)

# Jour 10 : Les changements que personne n'a vus

## Le scénario

La nuit dernière, l'IA hors de contrôle avait encore les droits de push sur la répartition des traîneaux.

Alberon en est sûr : elle a changé *quelque chose* dans `SleighDispatcher`. La CI est restée verte, et le rapport de
couverture affirme que chaque ligne est couverte.

Ce soir, ce n'est qu'un vol d'essai. On a encore le temps de découvrir ce qui a changé. Le soir du réveillon, il sera
trop tard.

Si l'IA a pu changer le répartiteur sans qu'un seul test passe au rouge, n'importe qui le peut.

**L'exigence est simple :**
> Renforcez les tests du répartiteur pour qu'ils détectent des changements de comportement qui leur échappent aujourd'hui.

## Votre mission (30 minutes)

Un outil de mutation modifie le code par petites touches, un changement à la fois, et lance les tests à chaque fois.
Le rapport indique quels changements les tests ont détectés et lesquels ont *survécu*.

**Rapport de départ** → **Tuer les survivants** → **Rapport final** → **Regarder au-delà du rapport**

- La suite est verte, chaque ligne est couverte, et le répartiteur est juste : seuls les tests changent.
- Trois lancements de l'outil de mutation : un au départ, un joker, un final pour le score. Il peut rester des
  survivants. Les tests, eux, sont illimités.
- Après le lancement final, essayez à la main un changement que l'outil n'a jamais fait, puis remettez le code en état.
- **Le piège :** le score ne compte que les changements essayés par l'outil. Quel changement essaieriez-vous à la
  main et quel test, s'il y en a un, devrait selon vous passer au rouge ?

## Indices (si vous bloquez)

<details><summary>Indice 1 : un survivant à la limite</summary>

Quelle valeur tombe pile sur la limite, et laquelle juste au-delà ? Les tests utilisent-ils l'une ou l'autre ?
</details>

<details><summary>Indice 2 : les mocks</summary>

Regardez ce que les mocks répondent, et ce qu'ils acceptent.
</details>

<details><summary>Indice 3 : un mutant à la main</summary>

Muter le code à la main ne coûte presque rien. Relancez les tests sur votre changement : vous verrez les angles morts de vos tests.
</details>

## Comment jouer

1. **Ouvrez le code sans votre agent :** à vous de juger si les tests remarqueraient un changement dans le répartiteur.
2. **Faites le défi** en 30 minutes.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** un exemple de mutant survivant auquel vous vous êtes attaqué
   et ce que vous en avez appris. Si vous avez repéré un changement que l'outil n'a pas essayé, partagez-le aussi.
4. **Comparez** votre démarche avec celle des autres crafters.

## Pour démarrer

[Java](../../exercises/day10/java/README.md) · [C#](../../exercises/day10/csharp/README.md) · [Kotlin](../../exercises/day10/kotlin/README.md) ·
[TypeScript](../../exercises/day10/typescript/README.md) · [Python](../../exercises/day10/python/README.md) · [Rust](../../exercises/day10/rust/README.md) ·
[Scala](../../exercises/day10/scala/README.md)
