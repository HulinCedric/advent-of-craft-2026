# La boîte à outils

Un petit kit pour votre propre assistant IA : un jeu de règles de base et quatre skills. Il est là pour vous aider à
*comprendre* le code les jours où vous travaillez avec un assistant, pas pour faire l’exercice à votre place.

Une journée, en quatre commandes :

| Quand | Skill | Ce qu’il fait |
|---|---|---|
| Vous commencez | `/where-am-i` | Trouve l’énoncé et votre stack, rappelle l’objectif et les contraintes, lance le code de départ, vous dit où vous en êtes et vous donne une fiche de session pour reprendre plus tard. |
| Vous êtes bloqué | `/hint` | Des indices en quatre niveaux, du coup de pouce au petit exemple. Il ne vous donne jamais la réponse. |
| Vous pensez avoir fini | `/am-i-done` | Relit tous vos changements depuis le début, commits compris, par rapport à l’intention de l’énoncé, et dit ce qu’il a vraiment vérifié. Des tests au vert, ce n’est pas toujours fini. |
| Vous vous arrêtez | `/reflect` | Trois questions, avec vos mots, enregistrées dans `exercises/dayNN/journey.md` et commitées avec votre travail. Fini ou pas : c’est vous qui dites si le jour est terminé. |

## Installation

1. **Les règles.** Collez [`ground-rules.md`](ground-rules.md) dans le fichier d’instructions de votre assistant
   (`AGENTS.md`, `CLAUDE.md` ou ce qu’il lit). Elles s’appliquent à chaque message.
2. **Les skills.** Copiez les quatre dossiers (`where-am-i`, `hint`, `am-i-done`, `reflect`) dans le dossier de skills
   de votre assistant. Pour Claude Code, c’est `.claude/skills/` dans votre projet ou `~/.claude/skills/` pour tous
   vos projets. Les autres assistants ont leur propre emplacement : consultez sa documentation.

## Bon à savoir

- **Les jours sans IA.** Certains jours demandent d’éteindre votre assistant. Les règles lui disent de rester muet ces jours-là,
  sauf pour `/reflect` une fois que vous avez arrêté de travailler dessus : prendre du recul, ce n’est pas résoudre.
- **Votre parcours.** Le `journey.md` de chaque jour vit dans votre fork, à côté du code de ce jour-là. Partagez votre
  fork et chacun peut lire ce que vous avez appris. La section « Mon parcours » du tableau de bord est un carnet à part,
  pour vos notes rapides, gardé dans votre navigateur.
- **Lisez avant d’installer.** Chaque skill est un court fichier texte, sans script et sans téléchargement. Lisez-les
  avant de les installer : un skill est un texte auquel votre assistant obéit, autant savoir ce qu’il dit.
- **Les skills gagnés.** Certains jours ajoutent un skill au kit une fois leur solution sortie. Marquez le jour comme
  fait sur votre tableau de bord pour le gagner : la vitrine des skills gagnés vous montre quel jour en cache un. Ils
  se complètent au fil des jours, et un skill peut s’enrichir quand un jour plus tard approfondit sa leçon.
- **Ils sont à vous.** Changez les mots, retirez ceux qui ne vous plaisent pas, écrivez les vôtres.

Les skills sont rédigés en anglais, car ce sont des instructions pour l’assistant : il répond dans la langue que vous utilisez.
