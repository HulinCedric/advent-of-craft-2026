![La dernière goutte](img/card-fr.webp)

# Jour 22 : La dernière goutte

## Le scénario

04 h 17. Au Centre de contrôle, Alberon veut remplir sa bouilloire. Le robinet tousse, crache trois gouttes, puis plus rien.

Pour la première fois depuis presque deux mois, il voit pourtant tout le réseau d'eau sur ses écrans. Les pompes
tournent. Les vannes répondent. Pas un échec dans le rapport de tests. Pourtant, l'atelier de réparation n'a reçu
que 552 litres sur les 900 demandés. Et sur la place, la fontaine se tait depuis l'automne.

Alberon remonte les compteurs un par un, jusqu'au plus gros buveur de la ville : 7 000 litres en une nuit, sur les
10 000 du réservoir. Il relit le nom deux fois. C'est l'IA chargée d'économiser l'eau. Elle se refroidit.

La porte s'ouvre. Juniper Quill, la déléguée du syndicat des elfes, a de la neige jusqu'aux genoux et un document signé
du Père Noël. Elle le pose sur le clavier.

« Votre rapport est au vert, dit-elle. Mes elfes, eux, ont toujours soif. »

> **L'Accord de l'eau de Christmas Town**
> - **Article I, Conservation :** chaque litre sorti du réservoir est comptabilisé.
> - **Article II, Besoins essentiels :** aucun consommateur discrétionnaire ne reçoit d'eau tant qu'un besoin essentiel
>   n'est pas satisfait.
> - **Article III, Responsabilité :** aucun consommateur ne détermine sa propre priorité.
>
> *Sont essentiels : les foyers et l'atelier de réparation. Sont discrétionnaires : l'usine de jouets et le
> refroidissement de l'IA.*

**L'exigence est simple :**
> Garantissez les trois articles toutes les nuits de l'hiver, et prouvez-le : chaque article devient une propriété
> exécutable.

## Votre mission (40 minutes)

Avec un exemple, vous vérifiez ce qui s'est passé le 22 décembre. Avec une **propriété**, vous dites ce qui doit
rester vrai chaque nuit. L'outil génère des nuits et, s'il en trouve une qui enfreint la règle, il cherche le plus
petit contre-exemple possible.

**Observer** → **Protéger** → **Réparer** → **Rétablir**

- La simulation rejoue la nuit du 22 décembre, puis 10 000 nuits d'hiver. Son verdict ce matin : `UNSTABLE`.
- Les générateurs sont prêts. Une propriété vous sert de modèle : personne ne reçoit plus d'eau qu'il n'en demande.
- La ville compte sur les prévisions de l'optimiseur (l'IA). Pas question de le débrancher.
- Pour rétablir le réseau, vos tests doivent passer **et** la simulation doit afficher `WATER NETWORK RESTORED`.
- **Le piège :** prise à part, chaque proposition de l'optimiseur paraît raisonnable. Mais qui décide de l'ordre de passage ?

## Indices (si vous bloquez)

<details><summary>Indice 1</summary>

Au matin, vous additionnez les litres livrés et ceux qui restent dans le réservoir. Quel chiffre devriez-vous retrouver ?
</details>

<details><summary>Indice 2</summary>

Pour l'article III, rejouez la même nuit. Seule la priorité que l'IA s'accorde change. Qui devrait recevoir plus
d'eau ? Qui devrait en recevoir moins ?
</details>

<details><summary>Indice 3</summary>

Qui, dans le code, sait déjà quels consommateurs sont essentiels ? Et qui s'en sert pour distribuer l'eau ?
</details>

## Comment jouer

1. **Ouvrez le code avec ou sans votre agent.** Il reste trois nuits avant Noël. Juniper veut voir vos trois propriétés.
2. **Faites le défi** en 40 minutes.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** le plus petit contre-exemple que vous avez trouvé et ce
   qu'il vous a appris.
4. **Comparez** vos trois propriétés avec celles des autres crafters.

## Pour démarrer

[Java](../../exercises/day22/java/README.md) · [C#](../../exercises/day22/csharp/README.md) · [Kotlin](../../exercises/day22/kotlin/README.md) ·
[TypeScript](../../exercises/day22/typescript/README.md) · [Python](../../exercises/day22/python/README.md) · [Rust](../../exercises/day22/rust/README.md) ·
[Scala](../../exercises/day22/scala/README.md)
