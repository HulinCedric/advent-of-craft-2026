# North Pole Post Office (TypeScript)

**Requires / Nécessite:** Node.js 24+ (`node -v`). Node runs the TypeScript sources directly: no build step. / Node
exécute directement les sources TypeScript : pas de compilation.

```bash
npm install            # once, for the tests / une fois, pour les tests
./post                 # macOS, Linux, Git Bash: list the commands / liste les commandes
post.cmd               # Windows (cmd, PowerShell)
./post audit           # 0/10 and Gate: OPEN at the start / 0/10 et Gate: OPEN au départ
./post reset           # empty run/ and start the morning again / vide run/ et recommence la matinée
npm test               # the tool's tests / les tests de l'outil
```

Names can be typed without accents (`--name "Leo Moreau"`). / Les noms peuvent être tapés sans accents.

| What / Quoi | Where / Où |
|---|---|
| The process / Le processus | `BINDER.md` |
| Letters / Lettres | `letters/inbox/` |
| Register, catalog, workshops / Registre, catalogue, ateliers | `data/` (read them through `post`) |
| The slip tool / L'outil des bons | `src/slips.ts` |
| What the old agent was told / Ce qu'on disait à l'ancien agent | `legacy/santa-gpt.md` |
| Today's run / La tournée du jour | `run/` (git-ignored) |

Skills go where your assistant loads them (`.claude/skills/`, `.github/skills/`, `.agents/skills/`, `.cursor/rules/`…).
/ Les skills vont là où votre assistant les charge.

## Known issues / Problèmes connus

- **`post sign` refused at your own keyboard**: the mintty window of Git Bash gives Node no terminal. Sign with
  `post.cmd` in PowerShell or cmd, Git Bash inside Windows Terminal, or `winpty ./post sign …`. / **`post sign` refusé
  alors que vous êtes au clavier** : la fenêtre mintty de Git Bash ne donne pas de terminal à Node. Signez avec
  `post.cmd` dans PowerShell ou cmd, Git Bash dans Windows Terminal, ou `winpty ./post sign …`.
- **`SyntaxError` or `Unknown file extension ".ts"`**: your Node is older than 24. / votre Node est antérieur à 24.
