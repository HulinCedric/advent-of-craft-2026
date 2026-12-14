![Jour 15 : La vanne au mauvais endroit](img/card-fr.webp)

# Jour 15 : La vanne au mauvais endroit

## Le scénario

À moins d'une semaine de Noël, l'eau est rationnée à Xmas Town après les dégâts laissés par les systèmes de l'IA. Alberon garde une priorité claire : l'atelier qui répare les fuites doit passer avant les usages non essentiels.

Le service de distribution fonctionne : il répartit l'eau, commande les vannes et prévient le tableau de bord. Les tests sont verts. Mais si la base de données ou le système de communication qui pilote les vannes change, cela ne devrait pas avoir d'impact sur le code du service de distribution, n'est-ce pas ? Et si la règle de priorité change, quels sont les impacts ?

**L'exigence est simple :**
> En cas de pénurie, alimenter l'atelier de réparation du réseau avant les usages non essentiels.

## Votre mission (30 minutes)

Repère : un **port** est un contrat côté application; un **adaptateur** relie ce contrat à un acteur ou à une technologie. Un port entrant permet à un acteur d'appeler l'application; un port sortant décrit un service dont l'application a besoin.

**Lire le système** → **Tracer le flux** → **Examiner les décisions** → **Proposer** → **Partager**

- Lancez les tests et reformulez la règle métier.
- Suivez la requête HTTP jusqu'au stockage, aux vannes et au tableau de bord. Dessinez les dépendances, puis repérez où la règle est appliquée et ce qui pourrait la faire varier.
- Dans `../../exercises/day15/<stack>/`, créez un diagramme de dépendances (par exemple `architecture.mmd` en Mermaid) et `architecture-proposal.md`. Dans ce dernier, justifiez une décision d'architecture et proposez un test qui protégerait la règle.
- Ne modifiez pas le code de l'application. L'API de démonstration expose `POST /distribution`, par exemple avec `{"availableLitres":30}`.
- **Le piège :** les frontières semblent déjà bien dessinées et le comportement est couvert par des tests. La règle restera-t-elle vraie si l'un des composants autour du cas d'usage change ?

### Concepts du système

| Concept | Question à se poser |
|---------|---------------------|
| Point d'entrée HTTP | Comment la requête entre-t-elle dans l'application ? |
| Assemblage des composants | Où les implémentations concrètes sont-elles choisies ? |
| Cas d'usage et ports | Qu'est-ce que le cas d'usage attend des composants qu'il appelle ? |
| Modèle de domaine et règle de répartition | Quelles données guident la décision, et où la priorité est-elle appliquée ? |
| Adaptateurs de stockage, de vannes et de tableau de bord | Quel rôle joue chaque adaptateur secondaire ? |
| Test de scénario | Quel comportement le test garantit-il ? |

## Indices (si vous bloquez)

<details><summary>Indice 1</summary>

Commencez par la route HTTP, puis suivez l'interface appelée par la route et les interfaces appelées par le cas d'usage.
</details>

<details><summary>Indice 2</summary>

Comparez la manière dont le domaine parcourt les zones avec la manière dont elles lui sont fournies.
</details>

## Comment jouer

1. **Ouvrez le code avec ou sans votre agent :** il peut vous aider à tracer le flux, mais la décision d'architecture reste la vôtre.
2. **Faites le défi** en 30 minutes.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** votre carte des dépendances, et expliquez votre proposition.
4. **Comparez** votre proposition avec celles des autres crafters. Imaginez un autre adaptateur de stockage qui renvoie les mêmes zones dans un ordre différent. Votre proposition garantit-elle toujours la règle métier ?

## Pour démarrer

[Java](../../exercises/day15/java/README.md) · [C#](../../exercises/day15/csharp/README.md) · [Kotlin](../../exercises/day15/kotlin/README.md) · [TypeScript](../../exercises/day15/typescript/README.md) · [Python](../../exercises/day15/python/README.md)
