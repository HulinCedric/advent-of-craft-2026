![Le Golem de givre](img/card-fr.webp)

# Jour 03 : Le Golem de givre

## Le scénario

Le Golem de givre garde le Grand Givre du pôle Nord. Il veille sur la température de la Terre et apporte la neige qui
rend Noël magique. Pas question de le détruire.

Chaque nuit, il se nourrit de la carte du givre, le système qui montre où le Grand Givre est fissuré. Nous avons
laissé ce code s'emmêler au point que plus personne n'en atteignait la source, et le Golem a grandi avec lui.
Aujourd'hui, il gèle d'autres systèmes : même les pompes du réservoir se sont arrêtées.

Personne ne touche au vrai Grand Givre. Alberon a construit une simulation de la carte du givre : vous y jouez vos
coups, et une équipe de maintenance les appliquera sur place, au Golem et aux pompes.

**L'exigence est simple :**
> Rendre au Golem sa taille normale : la complexité cognitive de chaque méthode doit passer sous le seuil de 6,
> sans que la carte du givre change.

**Commencez par l'exemple de partie dans [le README de votre stack](#pour-démarrer).** Les règles sont plus simples
à saisir quand on voit un coup se jouer : la taille annoncée, la commande saisie et la réaction du Golem.

La taille du Golem, c'est la somme des complexités cognitives de toutes les méthodes.

<details><summary>Comment compter les points</summary>

| Dans le code | Points | Exemple |
|---|---|---|
| `if`, boucle, `catch`, `switch`, ternaire | **1** + **1** par niveau d'imbrication dans un `if`, un `else`, une boucle ou une lambda | `for { for { if } }` → 1 + 2 + 3 = **6** |
| `else` | **1** à toute profondeur | `if (…) … else …` → **2** au premier niveau |
| `&&` ou `\|\|` | **1** par suite d'opérateurs identiques | `a && b && c` → **1** ; `a && b \|\| c` → **2** |
| Appel de méthode, `return`, stream | **0** en soi | `return drawMap()` → **0** |

</details>

## Votre mission

**Rencontrer le Golem** → **Jouer, un coup à la fois** → **Revoir la partie**

- Une seule méthode dessine toute la carte du givre. Ses tests sont au vert. Ils protègent le Grand Givre dans cette
  simulation. Vous pouvez modifier la méthode, mais ni sa signature publique ni les tests.
- Le simulateur d'Alberon affiche la taille du Golem et le nombre de vies qu'il vous reste sur les trois du départ.
- Faites une modification, puis jouez votre coup avec `play` en indiquant la taille que vous prévoyez pour le Golem.
  Le simulateur lance les tests. Tests verts : le coup est gardé. Tests rouges : le Grand Givre simulé se fissure,
  le coup est annulé et vous perdez une vie.
- Une méthode à 6 ou plus est un éclat de givre, et le Golem s'en nourrit. Une méthode à exactement 6 en est encore
  un.
- **Le piège :** même après une découpe, le Golem peut encore se nourrir des morceaux. Où une découpe enlève-t-elle
  vraiment de la complexité ?

## Indices (si vous bloquez)

<details><summary>Indice 1</summary>

Le `if` le plus profond de la carte coûte 9. Quelle part des 51 vient des cinq lignes les plus profondes ?
</details>

<details><summary>Indice 2</summary>

Plus le code est imbriqué, plus chaque `if` coûte cher. Que devient ce coût si la partie la plus profonde devient
une méthode à part, avec un nom ?
</details>

## Comment jouer

1. **Jouez sans IA.** Utilisez les outils de refactoring de votre IDE, mais masquez les mesures de complexité :
   c'est à vous d'annoncer la taille du Golem.
2. **Faites le défi :** rendez au Golem sa taille normale sans fissurer le Grand Givre.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** le coup qui a le plus compté, et pourquoi.
4. **Comparez** votre partie avec celle des autres crafters.

## Pour démarrer

[Java](../../exercises/day03/java/README.md) · [C#](../../exercises/day03/csharp/README.md) · [Kotlin](../../exercises/day03/kotlin/README.md) ·
[TypeScript](../../exercises/day03/typescript/README.md) · [Python](../../exercises/day03/python/README.md)
