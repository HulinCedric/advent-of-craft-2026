![Jour 14 : Le planificateur des rennes](img/card-fr.webp)

# Jour 14 : Le planificateur des rennes

## Le scénario

Alberon a invité le maître d'écurie à vérifier la formation des rennes. Il vient d'ouvrir le code du
planificateur des rennes, et vous fait signe d'approcher.

Alberon : « Regardez-moi ça. Tout le catalogue des patterns, juste pour trier neuf rennes. Et il n'y a que le maître
d'écurie qui s'en sert ! Une suite de 56 tests... je prends lequel pour vérifier ? »

Le maître d'écurie : « Mais ça marche sinon ? »

Alberon : « Ça marche. Jusqu'au jour où il faut le changer. »

Votre défi : simplifier le code et les tests pour que le prochain elfe puisse y retrouver toutes les règles dès son
premier jour.

**L'exigence est simple :**

> À partir d'une équipe de rennes, déterminez l'ordre dans lequel ils tireront le traîneau :
>
> - Rudolph est toujours en tête ;
> - les autres suivent, du plus rapide au plus lent ;
> - les rennes inaptes restent à l'écurie ;
> - une équipe compte de 2 à 9 rennes, dont au moins 2 sont aptes à voler.

## Votre mission (30 minutes)

**Lire** → **Trier les tests** → **Simplifier** → **Relire**

- Un golden master vérifie que le programme affiche bien la formation prévue pour ce soir.
- La formation ne doit pas changer. Les classes, les patterns et l'API, en revanche, n'ont rien de sacré.
- À vous de choisir quels tests garder, lesquels supprimer et par où commencer. Si vous ne finissez pas, ce n'est pas grave.
- **Le piège :** les 56 tests sont verts. La plupart vérifient quelque chose de vrai. Lesquels vous manqueraient
  s'ils disparaissaient ?

## Indices (si vous bloquez)

<details><summary>Indice 1</summary>

Un test passe au rouge après votre dernière modification. Avez-vous changé l'ordre des rennes ou seulement la façon
de le calculer ?

</details>

<details><summary>Indice 2</summary>

Deux tests vérifient parfois la même règle à des niveaux différents. Si vous supprimiez l'une des classes concernées,
lequel des deux tests aurait encore un sens ?

</details>

## Comment jouer

1. **Ouvrez le code avec ou sans votre agent :** l'agent qui a écrit ce service a suivi le ticket à la lettre.
   Si vous confiez le ménage au vôtre, qu'allez-vous écrire dans le ticket ?
2. **Faites le défi** en 30 minutes.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** le nombre de classes et de tests que vous avez gardés.
   Quel test avez-vous hésité à supprimer, et pourquoi ?
4. **Comparez** les tests que vous avez gardés avec ceux des autres crafters.

## Pour démarrer

[Java](../../exercises/day14/java/README.md) · [C#](../../exercises/day14/csharp/README.md) · [Kotlin](../../exercises/day14/kotlin/README.md) · [TypeScript](../../exercises/day14/typescript/README.md) · [Python](../../exercises/day14/python/README.md) · [Rust](../../exercises/day14/rust/README.md) · [Scala](../../exercises/day14/scala/README.md)
