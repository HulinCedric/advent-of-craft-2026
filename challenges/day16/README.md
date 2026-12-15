![Jour 16 : La paie des elfes, le syndicat tranche](img/card-fr.webp)

# Jour 16 : La paie des elfes, le syndicat tranche

## Le scénario

Mardi soir. Après deux jours de réunions, le Père Noël a enfin signé l'accord final sur la semaine de Noël avec le syndicat des elfes, et les fiches de paie partent vendredi.

Alberon a réglé les détails et validé un premier scénario avec Juniper Quill, la déléguée du syndicat, puis il vous a tout laissé : « Je n'ai pas eu le temps d'écrire les autres tests ni de toucher au code, et le syndicat a demandé un rapport écrit. Le premier scénario est validé, le reste est à vous. Faites en sorte que les règles puissent changer à un seul endroit : ces articles reviennent sur la table chaque mois de décembre. »

Il a aussi demandé de noter les questions ouvertes et de les lui envoyer, ainsi qu'à Juniper, car le temps presse.

**L'exigence est simple :**

> Appliquer les deux nouveaux articles de l'[accord](resources/union-agreement_FR.md) dans une semaine qui contient la
> veille de Noël :
> - **Article 2, prime de Noël :** les runs standard, de nuit et de haute saison paient 0,50 de plus par heure payée,
>   sur les 20 premières heures payées.
> - **Article 3, repos de nuit :** ces mêmes runs refusent un elfe de nuit qui n'est pas d'astreinte et qui a eu moins
>   de 8 heures de repos.
>
> Le compte rendu de l'accord donne la formulation exacte. Toutes les autres semaines sont payées exactement comme avant.

## Votre mission (40 minutes)

**Lire** → **La prime** → **Le repos de nuit** → **Un seul endroit par article**

- Les tests sont verts. Un golden master enregistre ce que paient les quatre runs une semaine ordinaire : les articles
  n'y touchent jamais.
- Le scénario d'Alberon prouve l'article 1 (l'astreinte), avec ses étapes. Le syndicat lit les scénarios, jamais le
  code.
- La formulation des scénarios et l'endroit où vit chaque article dans le code sont à vous de décider. Des petits pas,
  un commit à chaque fois.
- **Le piège :** chaque article touche trois runs, et chaque mois de décembre le syndicat peut en changer un. Ce
  jour-là, combien d'endroits ouvrirez-vous, dans les scénarios et dans le code ?

## Indices (si vous bloquez)

<details><summary>Indice 1</summary>

Lisez le scénario d'Alberon à voix haute. Juniper saurait-elle dire quel article il prouve sans ouvrir le code ? Écrivez les vôtres de la même façon.
</details>

<details><summary>Indice 2</summary>

Un refus est aussi un résultat. Entre l'étape qui lance la paie et celle qui vérifie le résultat, où va le refus ?
</details>

<details><summary>Indice 3</summary>

Posez l'accord à côté du code. Pour chaque article, qu'est-ce qui décide s'il s'applique : le run, l'elfe ou la semaine ? Qui devrait le savoir ?
</details>

## Comment jouer

1. **Ouvrez le code avec votre agent :** il écrira volontiers le
   Gherkin et les étapes. Que Juniper puisse lire le résultat, et l'endroit où finit chaque article, c'est votre choix.
2. **Faites le défi** en 40 minutes.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** un scénario dont vous êtes fier ou fière et l'endroit du
   code où vit son article, et ce que vous avez changé en chemin.
4. **Comparez** vos scénarios avec ceux des autres crafters.

## Pour démarrer

[Java](../../exercises/day16/java/README.md) · [C#](../../exercises/day16/csharp/README.md) · [Kotlin](../../exercises/day16/kotlin/README.md) · [TypeScript](../../exercises/day16/typescript/README.md) · [Python](../../exercises/day16/python/README.md) · [Rust](../../exercises/day16/rust/README.md) · [Scala](../../exercises/day16/scala/README.md)
