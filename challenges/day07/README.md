![Faire du pair avec un agent](img/card-fr.webp)

# Jour 07 : Faire du pair avec un agent

## Le scénario

Le Père Noël et Alberon ont discuté de l'adoption de l'IA hier soir, et ça a chauffé ! Des fenêtres brisées, des
mots échangés... Mais le Père Noël nous a assuré que c'est simplement leur façon de débattre.

La question : comment les nouveaux arrivants peuvent-ils rejoindre l'équipe d'ingénierie plus vite que d'habitude ?

Alberon veut faire du pair avec eux pendant 2 mois. « C'est comme ça qu'on a toujours fait ! » a-t-il lancé.

Le Père Noël veut utiliser l'IA pour accélérer le processus.

Votre défi : les aider à trancher, en travaillant sur le système de chargement du traîneau.

Le quai de chargement pèse les cadeaux et affiche `OK` ou `OVERLOAD` par rapport à une limite fixe de 500 kg.
Les elfes attellent maintenant plus de rennes, parfois moins, et personne ne se souvient de qui a écrit `printLoad`.

Cette fois, vous ne prendrez pas le clavier tout seul, mais vous ne le confierez pas non plus.

*Vous allez faire du pair avec un agent.*

**Le besoin réel est simple :**
> La limite est de 100 kg par renne, multipliée par la taille de l'attelage.

- `printLoad` reçoit le nombre de rennes en plus des cadeaux.
- Au-dessus de `100 kg x rennes`, il affiche `OVERLOAD`, sinon `OK <total>`. Pile à la limite, c'est encore `OK`.
  L'ancienne limite fixe de 500 kg correspond simplement à un attelage de 5 rennes.
- Le format d'affichage ne change pas.

## Votre mission (25 minutes)

Le pair programming a deux rôles : le **pilote** (driver) a les mains sur le clavier, le **navigateur**
(navigator) suit, anticipe et repère les problèmes. Chaque rôle peut être tenu par vous ou par l'agent, et vous
pouvez en changer.

**Écrivez votre skill de pair** → **Chargez-la dans votre agent** → **Faites du pair sur la fonctionnalité**

- Une skill est un court fichier d'instructions que votre agent charge. La vôtre met en place la session et
  commence par cette règle, avec vos propres mots si vous préférez :

  > Avant de toucher un fichier, le pilote annonce la prochaine étape en une phrase et le navigateur dit « go ».
  > Une étape est assez petite pour faire un commit à elle seule.

  Le reste vous appartient : quand les rôles changent (ou pas), un minuteur, poser une question avant toute
  action, la façon dont l'agent rend compte… Vous n'avez jamais écrit de skill ? `tutorial_FR.md` vous montre
  comment.
- Tout agent capable de charger des instructions fait l'affaire (Claude Code, OpenCode…).
- Votre `git log` est le journal de la session.
- **Le piège :** ajouter la fonctionnalité tient en trois lignes, et un agent la fera volontiers dès sa première
  étape. Que changeriez-vous d'abord pour la rendre facile ?

## Indice (si vous bloquez)

<details><summary>Indice</summary>

Regardez ce que fait `printLoad` en plus d'afficher.
</details>

## Comment jouer

1. **Ouvrez le code avec votre agent :** c'est tout l'enjeu, mais il ne touche à aucun fichier sans un « go ».
2. **Faites le défi en 25 minutes.**
3. **Postez sur [Discord](https://discord.gg/qEVTkqD4E)** votre skill, et ce que vous diriez au Père Noël et à
   Alberon sur l'intégration des nouveaux arrivants. Empruntez une idée à la skill de quelqu'un d'autre.
4. **Comparez** votre skill et votre `git log` avec ceux des autres crafters.

## Pour démarrer

[Java](../../exercises/day07/java/README.md) · [C#](../../exercises/day07/csharp/README.md) · [Kotlin](../../exercises/day07/kotlin/README.md) ·
[TypeScript](../../exercises/day07/typescript/README.md) · [Python](../../exercises/day07/python/README.md) · [Rust](../../exercises/day07/rust/README.md) ·
[Scala](../../exercises/day07/scala/README.md)
