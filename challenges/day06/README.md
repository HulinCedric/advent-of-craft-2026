![Jour 06 : Ateliers en crise](img/card-fr.webp)

# Jour 06 : Ateliers en crise

## Le scénario

La crise de l'eau frappe durement Xmas Town. Dès lundi, chaque atelier doit rationner son eau. Alberon, le nouveau
CTO, a ouvert un ticket, WATER-214, et il compte sur vous pour vous en occuper. On a besoin de lui dans un autre
quartier de la ville, où c'est encore pire. Il **vous** demande de revenir vers lui avec ce qui manque avant que quoi
que ce soit parte en production.

Ce qu'il a dit à ses collègues se trouve dans [deux courts échanges par e-mail](resources/emails/) entre Alberon,
Hazel (la directrice des ateliers) et le Père Noël. Rien de tout ça n'a atterri dans le ticket.

Alberon a eu le temps d'automatiser son inspection, le **WHIP** (*Water Health Inspection Protocol*, l'inspection
sanitaire de l'eau) : les `WhipAcceptanceTests`. « On ne réparera pas tout en un jour. Documentez chaque règle, et
implémentons les plus critiques. »

Une **tournée** (*shift*) est une période de travail d'un elfe (jour ou nuit). Chaque atelier a une **cuve**, et son
**stock** est le nombre de litres d'eau qu'il y reste.

**L'exigence est simple :**
> Calculer la ration d'eau quotidienne par elfe : 3 L par tournée. La tournée de nuit reçoit 50 % de plus.
> Si le stock de l'atelier est bas, réduire les rations.

## Votre mission (25 minutes)

**Implémenter le ticket** → **Lancer l'inspection** → **Réparer les deux règles critiques** → **Rapporter le reste**

- La ration de base (3 L par tournée) est déjà dans le calculateur de ration, avec son test unitaire. Le reste du ticket
  est pour vous, avec des tests unitaires. Une fois l'inspection lancée une première fois, ouvrez les e-mails.
- L'inspection, ce sont les `WhipAcceptanceTests` (ou `acceptance.sh` : mêmes scénarios). Ils vous disent *ce qui*
  échoue, jamais *pourquoi*. N'y touchez pas.
- Évaluez quelles sont les deux règles critiques en ce moment, et implémentez-les avec des tests unitaires. Le reste
  peut rester au rouge.
- Documentez chaque règle pour Alberon dans le **rapport des specs manquantes**, en trois parties : les règles
  implémentées, les règles laissées au rouge, et vos questions ouvertes.
- **Le piège :** le ticket a l'air complet, le code que vous en tirez a l'air propre, et l'inspection échoue quand même
  sur des règles absentes de WATER-214. Lesquelles ne peuvent pas attendre lundi, et comment savez-vous ce qu'elles
  disent vraiment ?

## Indices (si vous bloquez)

<details><summary>Indice 1</summary>

Regroupez les scénarios en échec par ce qu'ils ont en commun avant de chercher la cause.
</details>

<details><summary>Indice 2</summary>

Le code que vous avez écrit à partir du ticket contient des règles, lui aussi. Quel message les dit ?
</details>

<details><summary>Indice 3</summary>

Deux personnes ne sont pas d'accord dans les e-mails. Trouvez qui décide, et quel message arrive en dernier.
</details>

## Comment jouer

1. **Ouvrez le code avec ou sans votre agent :** à vous de voir. Si un agent écrit votre rapport, vérifiez chaque
   ligne dans sa source : le Père Noël ne veut plus jamais entendre « l'IA l'a compris comme ça ».
2. **Faites le défi en 25 minutes.**
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** les deux règles que vous avez choisies et pourquoi, et la
   première question que vous poseriez à Alberon.
4. **Comparez** vos deux règles avec celles des autres crafters.

## Pour démarrer

[Java](../../exercises/day06/java/README.md) · [C#](../../exercises/day06/csharp/README.md) · [Kotlin](../../exercises/day06/kotlin/README.md) ·
[TypeScript](../../exercises/day06/typescript/README.md) · [Python](../../exercises/day06/python/README.md) · [Rust](../../exercises/day06/rust/README.md) ·
[Scala](../../exercises/day06/scala/README.md)
