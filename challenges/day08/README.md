![Jour 08 : Pas de test rouge, pas de prime](img/card-fr.webp)

# Jour 08 : Pas de test rouge, pas de prime

## Le scénario

Chaque nuit, `LeakAlerts` surveille le niveau d'eau de chaque quartier de la ville de Noël. Quand un niveau baisse, il
bipe les elfes de l'équipe de nuit, pour que quelqu'un ferme les vannes avant que l'atelier soit à sec.

Cette semaine, les plaintes se sont empilées sur le bureau d'Alberon. Il les a accrochées au tableau et a mis une
prime sur chacune.

« Les avis, ça ne rapporte rien, dit Alberon. Montrez-moi un test qui échoue. Là, on peut discuter. »

| Prime | Signalé par | Ce qui s'est passé |
|---|---|---|
| 1 | Pip, équipe de nuit | « J'ai été bipé six fois pour la même baisse. » |
| 1 | L'équipe des capteurs | « Notre base sature toutes les nuits, et c'est pire quand l'équipe de nuit est nombreuse. » |
| 3 | L'équipe du build | « Le build échoue à peu près une nuit sur trois. On le relance, il passe. » |
| 5 | Wren, équipe de nuit | « Mardi soir, le réservoir nord s'est vidé. J'étais de garde. Mon bipeur n'a jamais sonné. » |

Tous les tests sont verts. Personne n'arrive à reproduire la nuit de Wren.

**L'exigence est simple :**
> Pour chaque signalement, montrez-moi ce qui a déraillé. Je veux voir le test échouer pour cette raison avant que
> vous touchiez au code. Alors seulement, vous pourrez corriger ce bug.

## Votre mission (40 minutes)

**Identifier une cause possible** → **La vérifier avec un test qui échoue** → **Corriger un bug**

- Pour réclamer une prime, écrivez un test qui échoue à cause du bug que vous soupçonnez.
- Corrigez un bug à la fois. Une fois son test au vert, vous pouvez refactorer tant que les tests qui passaient
  restent verts.
- **Le piège :** Un rapport de bug raconte ce qui s’est passé à un instant donné. Dans quelles autres circonstances
  un utilisateur ou un autre acteur de votre système pourrait-il être affecté de la même manière ?

## Indices (si vous bloquez)

<details><summary>Indice 1 : le build qui échoue une nuit sur trois</summary>

Un test qui n'échoue que de temps en temps attend une condition. Laquelle, et pouvez-vous la créer exprès ?
</details>

<details><summary>Indice 2 : la nuit de Wren</summary>

Qui d'autre était de garde avec Wren ? Qu'est-ce qui a pu mal tourner mardi soir, à part l'eau ?
</details>

<details><summary>Indice 3 : toujours Wren</summary>

Que devient le reste de l'équipe de nuit quand un bipeur dit non ?
</details>

## Comment jouer

1. **Ouvrez le code avec ou sans votre agent :** Alberon n'aime pas l'IA, mais il paie la preuve, pas les mains qui
   l'ont écrite. Vous avez écrit une skill de pairing hier ? Amenez-la : à deux, on attrape plus de bugs.
2. **Faites le défi en 40 minutes.**
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** votre tableau des primes : celles que vous avez réclamées,
   le test rouge dont vous êtes le plus fier, et la prime dont vous étiez le moins sûr. Gardez la nuit de Wren pour
   vous jusqu'à la sortie de la solution.
4. **Comparez** vos tests rouges avec ceux des autres crafters.

## Pour démarrer

[Java](../../exercises/day08/java/README.md) · [C#](../../exercises/day08/csharp/README.md) · [Kotlin](../../exercises/day08/kotlin/README.md) ·
[TypeScript](../../exercises/day08/typescript/README.md) · [Python](../../exercises/day08/python/README.md) · [Rust](../../exercises/day08/rust/README.md) ·
[Scala](../../exercises/day08/scala/README.md)
