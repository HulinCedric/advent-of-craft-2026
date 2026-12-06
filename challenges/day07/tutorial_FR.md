# Tutoriel : votre première skill

## C'est quoi, une skill ?

Une skill est un court fichier d'instructions que votre agent peut charger quand c'est pertinent. C'est un dossier
avec un seul fichier, `SKILL.md`, composé d'un petit en-tête (un nom et une description qui dit quand l'utiliser)
puis d'instructions en langage courant, écrites pour l'agent.

```markdown
---
name: pair-with-agent
description: Pair-program with the user in explicit driver and navigator roles. Use when the user says "let's pair".
---

<votre règle et votre déroulé, en mots simples>
```

La description compte : c'est elle qui permet à l'agent de décider quand la skill s'applique. Mettez-y les phrases
que vous allez dire (« on fait du pair », « tu pilotes »).

## Option 1 : demander à votre agent de l'écrire avec vous

Beaucoup d'environnements fournissent une skill d'aide pour ça, souvent appelée `skill-creator`. Si le vôtre en
a une, dites à l'agent ce que vous voulez et laissez-le vous poser des questions, par exemple :

> Utilise skill-creator pour m'aider à écrire une skill nommée pair-with-agent. Elle met en place une session
> de pair programming avec des rôles de pilote et de navigateur explicites. La règle : avant de toucher un
> fichier, le pilote annonce la prochaine étape en une phrase et le navigateur dit « go ».

Ensuite, relisez ce qu'il a écrit. C'est vous qui devrez la suivre. Raccourcissez-la, et supprimez ce que vous ne
feriez pas respecter.

Si votre environnement n'a pas cet assistant, demandez à n'importe quel agent d'ébaucher le fichier, ou passez à
l'option 2.

## Option 2 : l'écrire à la main

1. Créez un dossier portant le nom de la skill.
2. Mettez-y un `SKILL.md` avec l'en-tête ci-dessus et vos instructions.
3. Restez court. Une page de règles est une page de règles que personne ne suit.

## Où la mettre ?

| Agent | Emplacement (projet) |
|-------|----------------------|
| Claude Code | `.claude/skills/pair-with-agent/SKILL.md` |
| OpenCode | `.opencode/skills/pair-with-agent/SKILL.md` (il lit aussi `.claude/skills/`) |
| Autre agent | Consultez sa documentation, ou collez les instructions au début de votre session |

Ces emplacements sont des exemples et les environnements les changent : consultez la documentation de votre agent
pour connaître l'emplacement actuel. Vous pouvez aussi mettre la skill dans votre dossier utilisateur pour la
réutiliser dans tous vos projets.

## Comment faire pour que l'agent l'utilise ?

- Démarrez une nouvelle session après avoir créé le fichier : beaucoup d'agents ne découvrent les skills qu'au
  démarrage.
- Dites l'une des phrases de la description (« on fait du pair »), ou appelez la skill par son nom.
- Si l'agent semble l'ignorer, demandez-lui : « quelles skills as-tu chargées ? »

## Une bonne première skill, en quelques lignes

- La règle, copiée en haut.
- Qui fait quoi : pilote, navigateur.
- Quand les rôles changent et qui décide.
- Ce que l'agent demande au début : « qui pilote, toi ou moi ? »
- Ce que le pilote fait avant un changement : un commit, terminé par `[driver: human]` ou `[driver: agent]`.

Ensuite, essayez, repérez ce que l'agent ignore ou exagère, et corrigez la skill.
