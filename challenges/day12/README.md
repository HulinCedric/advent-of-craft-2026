![Le bureau de crédit de l'atelier du Père Noël](img/card-fr.webp)

# Jour 12 : Le bureau de crédit de l'atelier du Père Noël

## Le scénario

Les lutins demandent un **budget de fabrication** pour acheter les matériaux et les outils dont ils ont besoin pour leurs jouets.
Le bureau examine leurs livraisons passées, puis accorde tout ou partie du budget, ou refuse la demande.

Après l'échec de l'automatisation par l'IA, l'atelier a réembauché des lutins qui étaient partis.
Ils gardent leur historique de livraisons, mais leur ancienneté repart de zéro.
Le bureau les juge comme s'ils n'étaient jamais partis. Le Père Noël veut qu'ils fassent d'abord leurs preuves.

Une lettre lui est aussi parvenue : des lutins ont demandé 350, reçu 200, et personne ne leur a dit qu'ils étaient classés à risque moyen.

**L'exigence est simple :**
> - **Période d'essai :** si un lutin a moins d'un an d'ancienneté, refusez sa demande sans lui accorder de budget
>   et expliquez-lui qu'il est en période d'essai, quelles que soient ses livraisons passées.
> - **Fini les plafonds sans explication :** dites à chaque lutin classé à risque moyen qu'il relève de cette
>   catégorie et que son plafond est de 200, même si sa demande ne le dépasse pas.

## Votre mission (30 minutes)

**Lire et décider** → **Rouge, vert, refactoriser** → **Faire le bilan**

- Les tests sont verts. Le bureau calcule le score, évalue le risque et tranche au même endroit. La décision
  contient seulement le résultat et le budget.
- À vous de choisir où placer chaque règle : dans le score, l'évaluation du risque ou la décision finale. Hors
  période d'essai, les montants accordés ne changent pas. À vous de formuler les messages.
- Un seul mode pour tout le défi :
  - **TDD classique** (par défaut) : sans agent. Vous écrivez le test, puis le code le plus simple qui le fait passer,
    et vous refactorisez.
  - **TDD agentique :** votre agent écrit et exécute les tests et le code. Vous décidez où placer les règles.
    Avant qu'il écrive un test, accordez-vous sur l'exemple et sur la raison de son échec.
- **Le piège :** seuls certains lutins ont besoin d'une explication, et la décision n'a pas de place pour en donner une.
  Une fois les tests au vert, comment saurez-vous quels changements étaient demandés par un test rouge ?

## Indice (si vous bloquez)

<details><summary>Indice</summary>

Que répond aujourd'hui le bureau à un lutin réembauché qui a un excellent historique, ou à un lutin classé à risque
moyen qui demande 150 ? Qu'auriez-vous besoin de voir échouer avant de changer cette réponse ?
</details>

## Comment jouer

1. **Ouvrez le code avec ou sans votre agent :** une IA a construit ce bureau sans supervision. Cette fois, vous décidez
   de ce qui s'écrit. En mode agentique, une demande simple suffit pour démarrer.
2. **Faites le défi** en 30 minutes.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** le mode choisi, un test rouge qui a guidé un changement,
   et ce que vous avez laissé de côté ou retiré.
4. **Comparez** vos choix sur l'emplacement des règles avec ceux des autres crafters. Qu'est-ce qui a permis de
   limiter le changement dans chaque mode ?

## Pour démarrer

[Java](../../exercises/day12/java/README.md) · [C#](../../exercises/day12/csharp/README.md) · [Kotlin](../../exercises/day12/kotlin/README.md) ·
[TypeScript](../../exercises/day12/typescript/README.md) · [Python](../../exercises/day12/python/README.md) · [Rust](../../exercises/day12/rust/README.md) ·
[Scala](../../exercises/day12/scala/README.md)
