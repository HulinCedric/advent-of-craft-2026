![Mesurer l'impact d'un appel distant sur l'application de surveillance du réseau d'eau](img/card-fr.webp)

# Jour 04 : Mesurer l'impact d'un appel distant sur l'application de surveillance du réseau d'eau

## Le scénario

Le réseau d'eau de Christmas Town produit un rapport de santé pour ses stations de pompage.
Ce rapport donne les bonnes valeurs.
Pourtant, les performances du traitement diminuent avec le nombre de stations.
Un appel distant doit-il être répété pour chaque station ?

**L'exigence est simple :**
> Mesurez la performance actuelle, améliorez-la sans casser le comportement.

## Votre tâche (30 minutes)

1. Lancez les tests, puis mesurez la baseline avec 10, 100 et 1 000 stations.
2. Relevez la durée médiane, les appels unitaires et les appels groupés.
3. Identifiez le défaut qui fait croître le nombre d'accès au repository.
4. Corrigez le code, rejouez les mêmes mesures et vérifiez que la pression, les dates et les stations restent inchangées.
5. Une amélioration de la durée ne suffit pas.
Vérifiez aussi les compteurs : après correction, aucune mesure ne doit être chargée une station à la fois.
Une mesure plus rapide peut encore masquer un défaut si elle ne supprime pas les appels répétés.

## Fichiers

| Élément | Rôle | Question à poser |
|---|---|---|
| Le service du rapport de santé | Construit le rapport à partir des stations | Combien de fois interroge-t-il le repository pour N stations ? |
| Le repository factice | Simule les mesures distantes et compte les appels | Quelle opération peut remplacer la boucle d'appels unitaires ? |
| L'outil de mesure de référence | Calcule une médiane sur dix exécutions | Quelle tendance apparaît entre 10, 100 et 1 000 stations ? |
| Le benchmark optionnel | Compare plusieurs volumes avec le benchmark du stack | La durée seule suffit-elle à établir la correction ? |

## Comment jouer

1. **Ouvrez le code avec ou sans votre agent :** à vous de choisir. Si vous utilisez un agent, demandez-lui de mesurer
   avant de modifier, et lisez vous-même les compteurs.
2. **Faites le défi** en 30 minutes.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** vos mesures avant et après (médiane et compteurs), et ce que
   vous en retenez.
4. **Comparez** vos mesures avec celles des autres crafters.

## Pour commencer

Suivez les prérequis et les commandes exactes dans [le guide C#](../../exercises/day04/csharp/README.md), [le guide Java](../../exercises/day04/java/README.md), [le guide Kotlin](../../exercises/day04/kotlin/README.md), [le guide TypeScript](../../exercises/day04/typescript/README.md) ou [le guide Python](../../exercises/day04/python/README.md).

<details><summary>Indice 1 : où commence le problème ?</summary>

Comptez les appels autour de l'opération qui charge une mesure pour une station.
Combien y en a-t-il pour un rapport de 1 000 stations ?

</details>

<details><summary>Indice 2 : quelle opération doit remplacer la boucle ?</summary>

Cherchez une opération groupée dans l'interface du repository.
Elle attend les identifiants de toutes les stations et renvoie les mesures disponibles en un seul accès.

</details>


## Critères de validation

La correction est validée seulement si toutes les conditions sont vraies :

- les tests passent ;
- `Single measurement calls` vaut `0` ;
- `Batch measurement calls` vaut `1` ;
- `GetAllCalls` vaut `1` ;
- les mêmes données fonctionnelles sont produites avant et après.

