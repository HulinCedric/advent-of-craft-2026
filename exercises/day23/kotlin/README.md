# North Pole Post Office (Kotlin)

**Requires / Nécessite:** JDK 21+. Gradle comes with the wrapper. / Gradle est fourni par le wrapper.

The `post` tool rebuilds itself when a source changed. / L'outil `post` se reconstruit quand une source change.

```bash
./post                 # macOS, Linux, Git Bash: list the commands / liste les commandes
post.cmd               # Windows (cmd, PowerShell)
./post audit           # 0/10 and Gate: OPEN at the start / 0/10 et Gate: OPEN au départ
./post reset           # empty run/ and start the morning again / vide run/ et recommence la matinée
./gradlew test         # the tool's tests / les tests de l'outil (Windows: gradlew.bat test)
```

Names can be typed without accents (`--name "Leo Moreau"`). / Les noms peuvent être tapés sans accents.

| What / Quoi | Where / Où |
|---|---|
| The process / Le processus | `BINDER.md` |
| Letters / Lettres | `letters/inbox/` |
| Register, catalog, workshops / Registre, catalogue, ateliers | `data/` (read them through `post`) |
| The slip tool / L'outil des bons | `src/main/kotlin/com/christmastown/postoffice/Slips.kt` |
| What the old agent was told / Ce qu'on disait à l'ancien agent | `legacy/santa-gpt.md` |
| Today's run / La tournée du jour | `run/` (git-ignored) |

Skills go where your assistant loads them (`.claude/skills/`, `.github/skills/`, `.agents/skills/`, `.cursor/rules/`…).
/ Les skills vont là où votre assistant les charge.

## Known issues / Problèmes connus

- **The first `./post` is slow** (Gradle downloads itself and builds the tool, up to a minute). The next ones take a
  fraction of a second. / **Le premier `./post` est lent** (Gradle se télécharge et construit l'outil, jusqu'à une
  minute). Les suivants prennent une fraction de seconde.
- **`java: not found`**: put the JDK's `bin` on your `PATH`, or set `JAVA_HOME` (`post` uses it when set). / mettez le
  `bin` du JDK dans le `PATH`, ou définissez `JAVA_HOME` (`post` l'utilise s'il existe).
- **`post sign` refused at your own keyboard**: the mintty window of Git Bash gives Java no console. Sign with `post.cmd`
  in PowerShell or cmd, Git Bash inside Windows Terminal, or `winpty ./post sign …`. / **`post sign` refusé alors que
  vous êtes au clavier** : la fenêtre mintty de Git Bash ne donne pas de console à Java. Signez avec `post.cmd` dans
  PowerShell ou cmd, Git Bash dans Windows Terminal, ou `winpty ./post sign …`.
