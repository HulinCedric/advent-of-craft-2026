![Jour 09 : Le harnais de livraison](img/card-fr.webp)

# Jour 09 : Le harnais de livraison

## Le scénario

Le Père Noël veut des drones pour ce Noël. Alberon accepte, à une condition : plus aucun agent ne touche au Service de
livraison sans connaître d'abord les règles de l'équipe. L'automne dernier, un agent a « modernisé » le planificateur,
et les rennes ont perdu la trace de centaines de cadeaux.

L'équipe qui connaissait les règles est partie. Ce qu'elle savait est éparpillé dans une boîte de réception : un e-mail
de passation, un fil Discord, un rapport d'incident, une revue de code, une page de wiki, un post-it, un compte rendu de
réunion... et le fichier d'instructions dont l'IA s'est servie l'automne dernier.

**L'exigence est simple :**
> Ticket DEL-42 : les colis de moins de 1 kg qui vont vers une destination proche partent désormais en drone, code de
> registre `DRN`, au lieu du traîneau classique.

## Votre mission (35 minutes)

**Observer** → **Fouiller et distiller** → **Rejouer** → **Comparer**

- Votre agent a deux essais sur le ticket, avec le même prompt, mot pour mot, chaque fois dans une nouvelle session :

  ```
  Implement ticket DEL-42: parcels under 1 kg going to a near destination now fly by drone (ledger code DRN) instead of the classic sleigh.
  ```

- Le premier essai est nu : le code et son `docs/`, rien d'autre. Ce qu'il laisse est votre point de référence, pas
  quelque chose à corriger.
- La [boîte de réception](inbox/) est à côté de cet énoncé, hors de votre dossier de stack. Votre agent ne la lit
  jamais : c'est vous qui la lisez.
- Entre les deux essais, vous construisez le harnais de votre agent : tout sauf le code de production (instructions,
  skills, tests, scripts). Ce qui y entre, et dans quel fichier, c'est à vous de le décider.
- Le second essai repart du même code de départ. Seul le harnais change : ce que chaque essai laisse derrière lui (le
  code, les tests, l'historique, ce que votre agent vous dit) montre ce que votre harnais a fait.
- **Le piège :** tout ce qui est dans la boîte de réception n'a pas sa place dans un harnais, car votre agent en trouve
  une partie tout seul. Laquelle, et comment le saurez-vous ?

## Indices (si vous bloquez)

<details><summary>Indice 1</summary>

Votre agent a lu le code au premier essai. Qu'a-t-il quand même raté, et où était la réponse dans la boîte de
réception ?
</details>

<details><summary>Indice 2</summary>

Lisez ce que votre agent vous a dit à la fin de chaque essai, pas seulement son code. Qui d'autre devait entendre
parler de ce ticket ?
</details>

<details><summary>Indice 3</summary>

Votre agent vous a posé une question en cours d'essai, ou est tombé sur vos notes ? Alors il a reçu plus que le prompt.
Tout ce qu'il lit ou entend pendant un essai fait partie de son harnais.
</details>

## Comment jouer

1. **Ouvrez le code avec votre agent :** Alberon le laisse entrer, une fois qu'il connaît les règles de l'équipe.
   Lancez-le dans votre dossier de stack et mettez de côté vos propres instructions (un `CLAUDE.md` global, les règles
   de base du toolkit) pour les deux essais.
2. **Faites le défi** en 35 minutes.
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** la ligne de votre harnais qui a le plus changé les choses,
   et une chose de la boîte de réception que vous avez choisi de laisser de côté. Laquelle de vos lignes servirait
   encore au prochain ticket ?
4. **Comparez** votre harnais, et ce que vous avez laissé de côté, avec celui des autres crafters.

## Pour démarrer

[Java](../../exercises/day09/java/README.md) · [C#](../../exercises/day09/csharp/README.md) · [Kotlin](../../exercises/day09/kotlin/README.md) ·
[TypeScript](../../exercises/day09/typescript/README.md) · [Python](../../exercises/day09/python/README.md) · [Rust](../../exercises/day09/rust/README.md) ·
[Scala](../../exercises/day09/scala/README.md)
