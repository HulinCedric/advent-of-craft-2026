![Une nouvelle brèche dans l'architecture du réseau d'eau](img/card-fr.webp)

# Jour 21 : Une nouvelle brèche dans l'architecture du réseau d'eau

## Le scénario

Un deuxième exercice d'architecture pour démarrer cette dernière ligne droite jusqu'à Noël !

Même si cet exercice est indépendant, ceux qui ont fait le jour 15 en retrouveront ici la solution comme point de départ. Mais l'équipe a décidé d'aller plus loin en protégeant le domaine de la distribution d'eau avec des tests d'architecture. Ils sont verts : le domaine, l'application et les adaptateurs de la distribution d'eau respectent leurs frontières.

Entre-temps, une autre équipe a ajouté les notifications du tableau de bord. Les tests fonctionnels passent, la suite d'architecture aussi, et les alertes arrivent bien aux équipes.

**L'exigence est simple** :
> Le domaine du tableau de bord ne doit plus dépendre du modèle interne de la distribution d'eau. Les équipes doivent continuer à recevoir les mêmes alertes.

## Votre mission (30 minutes)

**Rappel des principes de l'architecture hexagonale**

Un *bounded context* est une partie du système avec son propre modèle métier. Un domaine qui ne dépend ni d'un adaptateur ni du modèle d'un autre contexte peut être testé et modifié indépendamment. Sinon, un changement dans un contexte peut casser l'autre, même si les alertes fonctionnent aujourd'hui. Les tests d'architecture rendent ces dépendances visibles, même quand une modification générée par une IA « fonctionne ».

**Lire les règles** → **Rendre le couplage visible** → **Corriger à la frontière**

- Les tests de départ sont tous verts. Les règles en place vérifient les frontières hexagonales de la distribution d'eau.
- C'est à vous d'écrire la règle qui protège le domaine du tableau de bord et de faire respecter cette frontière sans changer le comportement visible.
- Le modèle de la distribution d'eau reste dans son contexte. Les tests fonctionnels restent verts. Aucun bus de messages ni système d'événements n'est nécessaire.
- **Le piège :** le domaine du tableau de bord utilise directement le modèle de la distribution d'eau, et pourtant tous les tests passent. Quelle frontière manque dans la suite actuelle ?

## Indices (si vous bloquez)

<details><summary>Indice 1</summary>

Prenez une règle existante et demandez-vous quels types elle sélectionne. Une de ces règles s'applique-t-elle au domaine du tableau de bord ?
</details>

<details><summary>Indice 2</summary>

Suivez une allocation depuis la distribution d'eau jusqu'à l'alerte. Quel composant reçoit l'allocation juste avant que le domaine du tableau de bord ne la traite ?
</details>

## Comment jouer

1. **Ouvrez le code avec ou sans votre agent :** l'équipe a besoin de votre jugement pour décider quelle frontière protéger.
2. **Faites le défi** en 30 minutes.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** la règle que vous avez ajoutée et ce qu'elle détecte que les tests fonctionnels laissaient passer.
4. **Comparez** la portée de votre règle avec celle des autres crafters : quelles dépendances chacune laisse-t-elle passer ?

## Pour démarrer

[C#](../../exercises/day21/csharp/README.md)
[Java](../../exercises/day21/java/README.md)
[Kotlin](../../exercises/day21/kotlin/README.md)
[Python](../../exercises/day21/python/README.md)
[TypeScript](../../exercises/day21/typescript/README.md)
