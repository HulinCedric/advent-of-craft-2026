![Jour 18 : Faire le ménage dans le registre des cheminées](img/card-fr.webp)

# Jour 18 : Faire le ménage dans le registre des cheminées

## Le scénario

Le registre des cheminées recense toutes les cheminées de la Terre, même celles qui sont murées. Les tournées du traîneau de ce soir en dépendent.
La nuit dernière, on a demandé à un agent d’« optimiser » le registre. Il a supprimé des milliers de vraies cheminées.
Alberon a passé la nuit à les restaurer. Lui qui se méfiait déjà de tout ce qui a moins de 300 ans…

Ce matin, le même ticket est de retour sur son bureau. Il vous le confie.

*« Et si vous vous trompez, qui va encore passer une nuit blanche ? »*

**L'exigence est simple :**
> Faites le ménage dans le registre des cheminées : les vrais doublons doivent disparaître avant la tournée de ce soir.

## Votre mission (30 minutes)

**Reconstruire et rejouer** → **Écrire les règles** → **Faire le ménage** → **Vérifier les tournées**

- Vous pouvez reconstruire le registre tel qu'Alberon l'a laissé et rejouer les tournées du traîneau de ce soir.
- La commande `tidy` exécute une requête par règle. Un essai à blanc (*dry run*) montre ce qui serait supprimé.
  Vous pouvez modifier les règles et la commande.
- Le juge d'Alberon lance `tidy` sur un registre neuf. Au départ, un seul test est rouge : les vrais doublons sont toujours là.
  Laissez le juge et le rejeu des tournées tels quels.
- **Le piège :** une règle peut supprimer le bon nombre de lignes sans supprimer les bonnes. De quelles cheminées le traîneau a-t-il besoin ce soir ?

## Indices (si vous bloquez)

<details><summary>Indice 1</summary>

Quelles informations vous permettraient de dire que deux lignes désignent la même cheminée ?
</details>

<details><summary>Indice 2</summary>

Regardez les exemples affichés pour chaque règle lors de l'essai à blanc. Supprimeriez-vous toutes ces lignes ?
</details>

<details><summary>Indice 3</summary>

Vous découvrez ce soir qu'une de vos règles était mauvaise. Quelle commande lanceriez-vous pour restaurer les cheminées ?
</details>

## Comment jouer

1. **Ouvrez le code avec ou sans agent.** Dans les deux cas, lancez les tests d'Alberon pour voir ce qui cloche.
2. **Faites le défi** en 30 minutes.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E) :** comment avez-vous vérifié que votre règle supprimait les bonnes lignes ?
4. **Comparez** vos choix avec ceux des autres crafters. Quelles règles avez-vous gardées ? Comment restaureriez-vous le registre ?

## Pour démarrer

[Java](../../exercises/day18/java/README.md) · [C#](../../exercises/day18/csharp/README.md) · [Kotlin](../../exercises/day18/kotlin/README.md) ·
[TypeScript](../../exercises/day18/typescript/README.md) · [Python](../../exercises/day18/python/README.md) · [Rust](../../exercises/day18/rust/README.md) ·
[Scala](../../exercises/day18/scala/README.md)
