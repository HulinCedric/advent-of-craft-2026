# Chimney Registry (Java)

**Requirements:** JDK 21 or later (`java -version`) and Maven 3.9 or later (`mvn -v`). SQLite comes with the
`sqlite-jdbc` driver that Maven downloads: nothing native to install.

```
mvn -q package -DskipTests                                    # build the CLI (again after every code change)
java -jar target/chimney-registry.jar seed                    # rebuild last night's registry and tonight's routes in data/
java -jar target/chimney-registry.jar verify                  # replay tonight's sleigh routes
java -jar target/chimney-registry.jar tidy --dry-run          # what the rules in tidy-rules.sql would remove
java -jar target/chimney-registry.jar tidy                    # apply them (soft delete, prints the run id)
java -jar target/chimney-registry.jar undo [<run>]            # bring back the rows of one tidy (default: the latest)
java -jar target/chimney-registry.jar verify --restore-check  # routes, and can last night's registry be brought back?
mvn test                                                      # Alberon's judge, on a fresh registry
```

Run from this folder. The jar is what you run: rebuild it after you change the code (`mvn test` compiles on its own).
`seed` overwrites `data/` (git-ignored): run it again whenever you want last night's registry back. The registry is
`data/registry.db` (table `chimney`), the routes are `data/routes.db` (table `stop`). Any SQLite client opens them.

| In the brief | Here |
|---|---|
| tidy rules | `tidy-rules.sql` |
| the `tidy` command | `src/main/java/com/christmastown/registry/Tidy.java` |
| the `verify` command | `src/main/java/com/christmastown/registry/Verify.java` |
| Alberon's judge | `src/test/java/com/christmastown/registry/JudgeTest.java` |

---

**Prérequis :** JDK 21 ou plus récent (`java -version`) et Maven 3.9 ou plus récent (`mvn -v`). SQLite arrive avec
le pilote `sqlite-jdbc` que Maven télécharge : rien de natif à installer.

```
mvn -q package -DskipTests                                    # construit la CLI (à refaire après chaque modification du code)
java -jar target/chimney-registry.jar seed                    # reconstruit le registre de la nuit dernière et les tournées de ce soir dans data/
java -jar target/chimney-registry.jar verify                  # rejoue les tournées du traîneau de ce soir
java -jar target/chimney-registry.jar tidy --dry-run          # ce que les règles de tidy-rules.sql supprimeraient
java -jar target/chimney-registry.jar tidy                    # les appliquer (suppression logique, affiche l'id du passage)
java -jar target/chimney-registry.jar undo [<run>]            # ramène les lignes d'un passage (par défaut : le dernier)
java -jar target/chimney-registry.jar verify --restore-check  # les tournées, et peut-on retrouver le registre de la nuit dernière ?
mvn test                                                      # le juge d'Alberon, sur un registre neuf
```

À lancer depuis ce dossier. C'est le jar qui tourne : reconstruis-le après avoir modifié le code (`mvn test` compile
tout seul). `seed` écrase `data/` (ignoré par git) : relance-le dès que tu veux retrouver le registre de la nuit
dernière. Le registre est `data/registry.db` (table `chimney`), les tournées `data/routes.db` (table `stop`).
N'importe quel client SQLite les ouvre.

| Dans l'énoncé | Ici |
|---|---|
| règles de ménage | `tidy-rules.sql` |
| la commande `tidy` | `src/main/java/com/christmastown/registry/Tidy.java` |
| la commande `verify` | `src/main/java/com/christmastown/registry/Verify.java` |
| le juge d'Alberon | `src/test/java/com/christmastown/registry/JudgeTest.java` |
