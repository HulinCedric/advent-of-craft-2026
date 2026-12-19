# Chimney Registry (Kotlin)

**Requirements:** JDK 21 or later (`java -version`). The Gradle wrapper downloads Gradle and the dependencies on first
use, SQLite included (`sqlite-jdbc`): nothing native to install.

```
./gradlew -q run --args="seed"                    # rebuild last night's registry and tonight's routes in data/
./gradlew -q run --args="verify"                  # replay tonight's sleigh routes
./gradlew -q run --args="tidy --dry-run"          # what the rules in tidy-rules.sql would remove
./gradlew -q run --args="tidy"                    # apply them (soft delete, prints the run id)
./gradlew -q run --args="undo"                    # bring back the rows of the latest tidy (or: --args="undo <run>")
./gradlew -q run --args="verify --restore-check"  # routes, and can last night's registry be brought back?
./gradlew test                                    # Alberon's judge, on a fresh registry
```

Run from this folder. In PowerShell, use `.\gradlew.bat` with the same arguments
(`.\gradlew.bat -q run --args="tidy --dry-run"`). When a check fails, `verify` exits with code 1 and Gradle adds
`BUILD FAILED` after the output: read the lines above it.

`seed` overwrites `data/` (git-ignored): run it again whenever you want last night's registry back. The registry is
`data/registry.db` (table `chimney`), the routes are `data/routes.db` (table `stop`). Any SQLite client opens them.

| In the brief | Here |
|---|---|
| tidy rules | `tidy-rules.sql` |
| the `tidy` command | `src/main/kotlin/com/christmastown/registry/Tidy.kt` |
| the `verify` command | `src/main/kotlin/com/christmastown/registry/Verify.kt` |
| Alberon's judge | `src/test/kotlin/com/christmastown/registry/JudgeTest.kt` |

---

**Prérequis :** JDK 21 ou plus récent (`java -version`). Le wrapper Gradle télécharge Gradle et les dépendances au
premier lancement, SQLite compris (`sqlite-jdbc`) : rien de natif à installer.

```
./gradlew -q run --args="seed"                    # reconstruit le registre de la nuit dernière et les tournées de ce soir dans data/
./gradlew -q run --args="verify"                  # rejoue les tournées du traîneau de ce soir
./gradlew -q run --args="tidy --dry-run"          # ce que les règles de tidy-rules.sql supprimeraient
./gradlew -q run --args="tidy"                    # les appliquer (suppression logique, affiche l'id du passage)
./gradlew -q run --args="undo"                    # ramène les lignes du dernier passage (ou : --args="undo <run>")
./gradlew -q run --args="verify --restore-check"  # les tournées, et peut-on retrouver le registre de la nuit dernière ?
./gradlew test                                    # le juge d'Alberon, sur un registre neuf
```

À lancer depuis ce dossier. Sous PowerShell, utilise `.\gradlew.bat` avec les mêmes arguments
(`.\gradlew.bat -q run --args="tidy --dry-run"`). Quand une vérification échoue, `verify` sort avec le code 1 et Gradle
ajoute `BUILD FAILED` après la sortie : lis les lignes au-dessus.

`seed` écrase `data/` (ignoré par git) : relance-le dès que tu veux retrouver le registre de la nuit dernière. Le
registre est `data/registry.db` (table `chimney`), les tournées `data/routes.db` (table `stop`). N'importe quel client
SQLite les ouvre.

| Dans l'énoncé | Ici |
|---|---|
| règles de ménage | `tidy-rules.sql` |
| la commande `tidy` | `src/main/kotlin/com/christmastown/registry/Tidy.kt` |
| la commande `verify` | `src/main/kotlin/com/christmastown/registry/Verify.kt` |
| le juge d'Alberon | `src/test/kotlin/com/christmastown/registry/JudgeTest.kt` |
