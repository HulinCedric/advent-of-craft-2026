# North Pole Post Office (C#)

**Requires / Nécessite:** .NET SDK 10 (`dotnet --version`)

The `post` tool rebuilds itself when a source file changed (a second or two, then about 0.2 s a call). / L'outil `post`
se reconstruit quand une source change (une ou deux secondes, puis environ 0,2 s par appel).

```bash
./post                 # macOS, Linux, Git Bash: list the commands / liste les commandes
post.cmd               # Windows (cmd, PowerShell)
./post audit           # 0/10 and Gate: OPEN at the start / 0/10 et Gate: OPEN au départ
./post reset           # empty run/ and start the morning again / vide run/ et recommence la matinée
dotnet test            # the tool's tests / les tests de l'outil
```

Names can be typed without accents (`--name "Leo Moreau"`). / Les noms peuvent être tapés sans accents.

| What / Quoi | Where / Où |
|---|---|
| The process / Le processus | `BINDER.md` |
| Letters / Lettres | `letters/inbox/` |
| Register, catalog, workshops / Registre, catalogue, ateliers | `data/` (read them through `post`) |
| The slip tool / L'outil des bons | `src/PostOffice/Slips.cs` |
| The tool's tests / Les tests de l'outil | `tests/PostOffice.Tests/` |
| What the old agent was told / Ce qu'on disait à l'ancien agent | `legacy/santa-gpt.md` |
| Today's run / La tournée du jour | `run/` (git-ignored) |

Skills go where your assistant loads them (`.claude/skills/`, `.github/skills/`, `.agents/skills/`, `.cursor/rules/`…).
/ Les skills vont là où votre assistant les charge.

## Known issues / Problèmes connus

- **`post sign` refused at your own keyboard**: the mintty window of Git Bash gives .NET no console. Sign with `post.cmd`
  in PowerShell or cmd, Git Bash inside Windows Terminal, or `winpty ./post sign …`. / **`post sign` refusé alors que
  vous êtes au clavier** : la fenêtre mintty de Git Bash ne donne pas de console à .NET. Signez avec `post.cmd` dans
  PowerShell ou cmd, Git Bash dans Windows Terminal, ou `winpty ./post sign …`.
- **A compile error in the tool**: `post` prints it and stops (exit 1) until the code builds again. / **Une erreur de
  compilation dans l'outil** : `post` l'affiche et s'arrête (code 1) jusqu'à ce que le code compile de nouveau.
