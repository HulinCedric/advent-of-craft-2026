# Jour 03 : Le Golem de givre

Le but n'est pas de finir. C'est de prédire la taille du Golem après chaque modification. Chaque étape ci-dessous
donne sa taille : comparez-la à vos annonces.

## Étape 1 : Compter les points de départ

Une rupture coûte 1 point, plus 1 par niveau d'imbrication. Six lignes comptent les voisins. Voici ce qu'elles
ajoutent à la taille du Golem :

```java
for (int dy = -1; dy <= 1; dy++) {                          // 4
    for (int dx = -1; dx <= 1; dx++) {                      // 5
        if (dy != 0 || dx != 0) {                           // 6 + 1
            ...
            if (ny >= 0 && ny < frost.length) {             // 7 + 1
                if (nx >= 0 && nx < frost[ny].length) {     // 8 + 1
                    if (frost[ny][nx] == 'X') {             // 9
```

Cela fait 42 sur les 51. Les 9 autres : les deux boucles des rangées, le `if` de la fissure, son `else` et le `if` de
la dernière rangée.

*Pourquoi cette étape :* quand vous savez d'où viennent les 51 points, vous pouvez estimer combien votre modification
va en enlever.

## Étape 2 : Extraire le comptage des voisins

Sélectionnez de `int cracks = 0;` jusqu'à la fin des deux boucles des voisins, puis Extract Method. Nommez la
méthode d'après la question à laquelle elle répond.

```java
} else {
    map.append((char) ('0' + cracksAround(frost, y, x)));
}
```

```java
private static int cracksAround(char[][] frost, int y, int x) {
    int cracks = 0;
    for (int dy = -1; dy <= 1; dy++) {
        for (int dx = -1; dx <= 1; dx++) {
            if (dy != 0 || dx != 0) {
                ...
```

**Taille : 51 → 33.** `render` 9, `cracksAround` 24 : encore un éclat de givre.

*Pourquoi cette étape :* en extrayant les boucles, on remet leur niveau d'imbrication à zéro. Mêmes boucles,
18 points de moins. Quelle taille aviez-vous annoncée ?

## Étape 3 : Une question, un nom

Trois `if` imbriqués posent deux questions : ce voisin est-il sur la carte, et est-il fissuré ? Donnez une méthode à
chacune.

```java
if (dy != 0 || dx != 0) {
    if (isCracked(frost, y + dy, x + dx)) {
        cracks++;
    }
}
```

```java
private static boolean isCracked(char[][] frost, int y, int x) {
    return isOnTheMap(frost, y, x) && frost[y][x] == CRACK;
}

private static boolean isOnTheMap(char[][] frost, int y, int x) {
    return y >= 0 && y < frost.length && x >= 0 && x < frost[y].length;
}
```

**Taille : 33 → 22.** `cracksAround` 11, `isCracked` 1, `isOnTheMap` 1.

*Pourquoi cette étape :* un nom de méthode révèle l'intention que trois conditions imbriquées cachent. Une découpe
qu'on ne sait pas nommer est une mauvaise découpe : elle déplace la complexité, elle ne l'enlève pas.

⚠ **Le bord du Grand Givre n'est pas droit.** `frost[0].length` au lieu de `frost[y].length` se lit comme « c'est une
grille ». Un test fixe les rangées de longueurs différentes : ce coup-là fissure le Grand Givre.

## Étape 4 : Huit voisins, pas neuf cases

`dy` et `dx` parcourent neuf cases, puis un `if` écarte celle du centre. Un bloc a huit voisins : dites-le dans le
code.

```java
private static final List<Step> NEIGHBOURS = List.of(
    new Step(-1, -1), new Step(-1, 0), new Step(-1, 1),
    new Step(0, -1), new Step(0, 1),
    new Step(1, -1), new Step(1, 0), new Step(1, 1));

private static long cracksAround(char[][] frost, int y, int x) {
    return NEIGHBOURS.stream()
        .filter(step -> isCracked(frost, y + step.dy(), x + step.dx()))
        .count();
}

private record Step(int dy, int dx) {
}
```

**Taille : 22 → 11.** `cracksAround` 0. `render` est toujours à 9.

*Pourquoi cette étape :* le domaine a des voisins, alors le code reçoit un objet `NEIGHBOURS`. Une fois qu'il existe,
la vérification « est-ce moi ? » n'a plus rien à vérifier.

- ⚠ **Dérouler les boucles.** Neuf `if` à plat, un par case : plus d'imbrication, et ils coûtent 9. La largeur
  remplace la profondeur.
- **Variante : extraire le corps de la boucle.** Gardez `for { for { … } }` et sortez le `if` dans une méthode à
  part : les boucles coûtent 3. Très bien si vous préférez les boucles simples.
- Fusionner la vérification du centre dans une seule condition laisse `for { for { if } }` : 1 + 2 + 3 = 6, encore un
  éclat.

## Étape 5 : Une clause de garde pour le bloc

Le `if` de la fissure et son `else` sont deux boucles plus bas dans `render`. Extrayez le bloc et sortez tôt.

```java
for (int x = 0; x < frost[y].length; x++) {
    map.append(renderBlock(frost, y, x));
}
```

```java
private static String renderBlock(char[][] frost, int y, int x) {
    if (isCracked(frost, y, x)) {
        return String.valueOf(CRACK);
    }
    return String.valueOf(cracksAround(frost, y, x));
}
```

**Taille : 11 → 8.** `render` 5, `renderBlock` 1. Plus aucun éclat de givre : le Golem a retrouvé sa taille normale.

*Pourquoi cette étape :* un `else` coûte toujours 1 ; un `return` ne coûte rien. Une fissure, c'est juste une autre
question que le code sait déjà poser : `isCracked`.

## Pour aller plus loin

Encore quelques minutes ? Avec `joining("\n")`, plus besoin de vérifier si c'est la dernière rangée.

```java
public static String render(char[][] frost) {
    return IntStream.range(0, frost.length)
        .mapToObj(y -> renderRow(frost, y))
        .collect(Collectors.joining("\n"));
}

private static String renderRow(char[][] frost, int y) {
    return IntStream.range(0, frost[y].length)
        .mapToObj(x -> renderBlock(frost, y, x))
        .collect(Collectors.joining());
}
```

**Taille : 8 → 3.** `render` et `renderRow` 0.

*Pourquoi ça vaut le coup :* la carte, ce sont des rangées jointes par un saut de ligne, et maintenant le code dit
exactement ça. La taille 3 n'est pas l'objectif ; zéro éclat, si.

## Vous devriez arriver à

```java
package xmastown.greatfrost;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * The frost map the Frost Golem reads every night, to know where the Great Frost needs refreezing.
 *
 * <p>The survey comes in one row per line: 'X' is a crack, '.' is solid frost. On the map, a crack stays an 'X'
 * and every block of solid frost shows how many of its eight neighbours are cracked. Rows are separated by '\n'.
 */
public class FrostMap {

    private static final char CRACK = 'X';

    private static final List<Step> NEIGHBOURS = List.of(
        new Step(-1, -1), new Step(-1, 0), new Step(-1, 1),
        new Step(0, -1), new Step(0, 1),
        new Step(1, -1), new Step(1, 0), new Step(1, 1));

    public static String render(char[][] frost) {
        return IntStream.range(0, frost.length)
            .mapToObj(y -> renderRow(frost, y))
            .collect(Collectors.joining("\n"));
    }

    private static String renderRow(char[][] frost, int y) {
        return IntStream.range(0, frost[y].length)
            .mapToObj(x -> renderBlock(frost, y, x))
            .collect(Collectors.joining());
    }

    private static String renderBlock(char[][] frost, int y, int x) {
        if (isCracked(frost, y, x)) {
            return String.valueOf(CRACK);
        }
        return String.valueOf(cracksAround(frost, y, x));
    }

    private static long cracksAround(char[][] frost, int y, int x) {
        return NEIGHBOURS.stream()
            .filter(step -> isCracked(frost, y + step.dy(), x + step.dx()))
            .count();
    }

    private static boolean isCracked(char[][] frost, int y, int x) {
        return isOnTheMap(frost, y, x) && frost[y][x] == CRACK;
    }

    private static boolean isOnTheMap(char[][] frost, int y, int x) {
        return y >= 0 && y < frost.length && x >= 0 && x < frost[y].length;
    }

    private record Step(int dy, int dx) {
    }
}
```

Le code, dans chaque stack : [Java](../../solutions/day03/java) · [C#](../../solutions/day03/csharp) · [Kotlin](../../solutions/day03/kotlin) ·
[TypeScript](../../solutions/day03/typescript) · [Python](../../solutions/day03/python).

## Partagez votre expérience

- Quelle annonce vous a le plus surpris, et qu'attendiez-vous du coup ?
- Y a-t-il eu une méthode que vous n'arriviez pas à nommer ? Qu'en avez-vous fait ?
- Comment les vies ont-elles changé votre façon de jouer ?

## Récap

**À retenir :**

1. L'imbrication multiplie. Extrayez d'abord la partie la plus profonde : les mêmes lignes coûtent moins une fois
   qu'elles ont un nom.
2. Révélez les intentions avec des méthodes. Chaque méthode répond à une question que vous savez nommer : « est-il sur
   la carte ? », « est-il fissuré ? », « combien de fissures autour ? ».
3. Rendez explicites les objets qui ont du sens pour le domaine. Un bloc a huit voisins : une fois `NEIGHBOURS` en
   place, les boucles et la vérification « est-ce moi ? » disparaissent.
4. Faites la modification, puis indiquez à `play` la taille que vous prévoyez.
