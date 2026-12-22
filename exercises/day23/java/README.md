# North Pole Post Office (Java)

**Requires / Nécessite:** JDK 21+ (Maven only to run the tests / Maven seulement pour les tests)

The `post` tool recompiles itself when a source file changed. / L'outil `post` se recompile quand une source change.

```bash
./post                 # macOS, Linux, Git Bash: list the commands / liste les commandes
post.cmd               # Windows (cmd, PowerShell)
./post audit           # 0/10 and Gate: OPEN at the start / 0/10 et Gate: OPEN au départ
./post reset           # empty run/ and start the morning again / vide run/ et recommence la matinée
mvn test               # the tool's tests / les tests de l'outil
```

Names can be typed without accents (`--name "Leo Moreau"`). / Les noms peuvent être tapés sans accents.

| What / Quoi | Where / Où |
|---|---|
| The process / Le processus | `BINDER.md` |
| Letters / Lettres | `letters/inbox/` |
| Register, catalog, workshops / Registre, catalogue, ateliers | `data/` (read them through `post`) |
| The slip tool / L'outil des bons | `src/main/java/com/christmastown/postoffice/Slips.java` |
| What the old agent was told / Ce qu'on disait à l'ancien agent | `legacy/santa-gpt.md` |
| Today's run / La tournée du jour | `run/` (git-ignored) |

Skills go where your assistant loads them (`.claude/skills/`, `.github/skills/`, `.agents/skills/`, `.cursor/rules/`…).
/ Les skills vont là où votre assistant les charge.

## Known issues / Problèmes connus

- **`javac: command not found`**: `post` compiles itself, so it needs the JDK's `bin` on your `PATH`, not only
  `JAVA_HOME` (Maven is fine with `JAVA_HOME` alone). Add `$JAVA_HOME/bin` (Windows: `%JAVA_HOME%\bin`) and open a new
  terminal. / `post` se compile lui-même : il faut le `bin` du JDK dans le `PATH`, pas seulement `JAVA_HOME` (Maven se
  contente de `JAVA_HOME`). Ajoutez `$JAVA_HOME/bin` (Windows : `%JAVA_HOME%\bin`) et ouvrez un nouveau terminal.
- **`post sign` refused at your own keyboard**: the mintty window of Git Bash gives Java no console. Sign with `post.cmd`
  in PowerShell or cmd, Git Bash inside Windows Terminal, or `winpty ./post sign …`. / **`post sign` refusé alors que
  vous êtes au clavier** : la fenêtre mintty de Git Bash ne donne pas de console à Java. Signez avec `post.cmd` dans
  PowerShell ou cmd, Git Bash dans Windows Terminal, ou `winpty ./post sign …`.
- **`WARNING: sun.misc.Unsafe …` / `Final field … mutated reflectively`** on JDK 25+: printed by Maven itself, harmless.
  / Affichés par Maven lui-même sur JDK 25+, sans conséquence.
