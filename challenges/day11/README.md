![Jour 11 : La paie des elfes](img/card-fr.webp)

# Jour 11 : La paie des elfes

## Le scénario

Vendredi, c'est presque jour de paie pour les elfes !

Santa et Alberon se disputent encore. Les fiches de paie partent dans deux jours, et le syndicat des elfes réclame une **prime d'astreinte pour la veille de Noël** sur la paie de cette année.

Santa : « Demande à l'agent. C'est une petite modification. Et le syndicat négocie encore, d'autres règles vont arriver. Autant aller vite. »
Alberon : « D'autres règles ? Sur ce truc ? Non, personne touche à ce code rouillé avant qu'il soit plus simple. Et avant le prochain ticket ! »

Votre défi : livrer la règle, et laisser la paie dans un état qui permette à Alberon de dormir la nuit.

**L'exigence est simple :**

> Dans une semaine qui contient la veille de Noël (24 décembre), un elfe marqué « d'astreinte » est payé à
> l'astreinte par **le payrun qui l'aurait normalement payé** :
> - chaque heure de la feuille de temps est payée, au double du taux de base (équipe de jour) ou au triple (équipe de nuit) ;
> - ni prime saisonnière, ni majoration de nuit, ni plafond hebdomadaire ;
> - moins de 11 heures de repos et l'elfe est **refusé** : le payrun échoue, comme pour le plafond hebdomadaire ;
> - le libellé de la fiche de paie est `ON-CALL`.
>
> Tous les autres elfes et toutes les autres semaines sont payés exactement comme avant.

**Ce que le syndicat est en train de négocier (pas encore une exigence) :**

> Dans une semaine qui contient la veille de Noël, les payruns standard, de nuit et de haute saison paient
> **0,50 de plus par heure**, ajouté tout à la fin, après la prime saisonnière et la majoration de nuit.
> Les heures supplémentaires n'y ont pas droit, ni les elfes payés à l'astreinte.

Santa dit que ça arrivera probablement. Alberon dit que ça arrivera c'est sûr, et qu'il y en aura une autre derrière.

## Votre mission (35 minutes)

**Lire** → **Livrer la règle** → **Chiffrer la suivante** → **La rendre moins chère** → **Relire**

- Les tests sont verts. Un golden master enregistre ce que les quatre payruns versent aujourd'hui et échoue si quoi
  que ce soit change.
- Le roster de test contient déjà une semaine avec la veille de Noël. La règle arrive avec son propre test.
- Chiffrer la règle suivante, c'est l'imaginer, pas la construire : à quoi ressemblerait le code si vous l'ajoutiez
  maintenant ?
- Jusqu'où aller pour la rendre moins chère, c'est à vous de décider : des étapes sûres, le golden master vert, un
  commit à chaque fois. Ne pas finir, ça va ; tout réécrire, non.
- À la fin, vous savez expliquer chaque payrun de haut en bas et dire quelles règles il applique.
- **Le piège :** la règle est petite, et d'autres arrivent. Qu'est-ce que votre modification rend plus difficile la
  prochaine fois ?

## Indices (si vous bloquez)

<details><summary>Indice 1</summary>

Comptez les endroits que vous devez modifier pour ajouter la règle. Est-ce le nombre que vous attendiez ?
</details>

<details><summary>Indice 2</summary>

Regardez les combinaisons des arguments booléens, et celles qui ne peuvent jamais arriver. À quoi ressembleraient les quatre payruns si chacun était écrit seul, sans méthode partagée ?
</details>

## Comment jouer

1. **Ouvrez le code avec votre agent :** Santa dit que c'est une petite modification, et l'agent la fera volontiers.
   L'état de la paie après, c'est votre décision.
2. **Faites le défi** en 35 minutes.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** combien d'endroits la règle suivante toucherait, avant et
   après vos changements, et ce que le code vous a montré en chemin.
4. **Comparez** vos quatre payruns avec ceux des autres crafters.

## Pour démarrer

[Java](../../exercises/day11/java/README.md) · [C#](../../exercises/day11/csharp/README.md) · [Kotlin](../../exercises/day11/kotlin/README.md) ·
[TypeScript](../../exercises/day11/typescript/README.md) · [Python](../../exercises/day11/python/README.md) · [Rust](../../exercises/day11/rust/README.md) ·
[Scala](../../exercises/day11/scala/README.md)
