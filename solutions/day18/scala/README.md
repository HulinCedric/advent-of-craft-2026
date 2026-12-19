# Chimney Registry (Scala)

**Requirements:** JDK 21+ and sbt 2 (`sbt --version`). SQLite comes as a library (`sqlite-jdbc`): nothing native to
install. The first `sbt` call downloads Scala and the libraries; later calls reuse a running sbt server.

```
sbt compile
sbt "run seed"                    # rebuild last night's registry and tonight's routes in data/
sbt "run verify"                  # replay tonight's sleigh routes
sbt "run tidy --dry-run"          # what the rules in tidy-rules.sql would remove
sbt "run tidy"                    # apply them (soft delete, prints the run id)
sbt "run undo [<run>]"            # bring back the rows of one tidy (default: the latest)
sbt "run verify --restore-check"  # routes, and can last night's registry be brought back?
sbt test                          # Alberon's judge, on a fresh registry
```

Run from this folder (the one with `tidy-rules.sql`): the CLI reads `tidy-rules.sql` and writes `data/` here. `seed`
overwrites `data/` (git-ignored): run it again whenever you want last night's registry back. The registry is
`data/registry.db` (table `chimney`), the routes are `data/routes.db` (table `stop`). Any SQLite client opens them.

| In the brief | Here |
|---|---|
| tidy rules | `tidy-rules.sql` |
| the `tidy` command | `src/main/scala/com/christmastown/registry/Tidy.scala` |
| the `verify` command | `src/main/scala/com/christmastown/registry/Verify.scala` |
| Alberon's judge | `src/test/scala/com/christmastown/registry/JudgeSuite.scala` |

---

**Prérequis :** JDK 21+ et sbt 2 (`sbt --version`). SQLite arrive en bibliothèque (`sqlite-jdbc`) : rien de natif à
installer. Le premier appel à `sbt` télécharge Scala et les bibliothèques ; les suivants réutilisent un serveur sbt
déjà lancé.

```
sbt compile
sbt "run seed"                    # reconstruit le registre de la nuit dernière et les tournées de ce soir dans data/
sbt "run verify"                  # rejoue les tournées du traîneau de ce soir
sbt "run tidy --dry-run"          # ce que les règles de tidy-rules.sql supprimeraient
sbt "run tidy"                    # les appliquer (suppression logique, affiche l'id du passage)
sbt "run undo [<run>]"            # ramène les lignes d'un passage (par défaut : le dernier)
sbt "run verify --restore-check"  # les tournées, et peut-on retrouver le registre de la nuit dernière ?
sbt test                          # le juge d'Alberon, sur un registre neuf
```

À lancer depuis ce dossier (celui qui contient `tidy-rules.sql`) : la CLI lit `tidy-rules.sql` et écrit `data/` ici.
`seed` écrase `data/` (ignoré par git) : relancez-le dès que vous voulez retrouver le registre de la nuit dernière. Le
registre est `data/registry.db` (table `chimney`), les tournées `data/routes.db` (table `stop`). N'importe quel client
SQLite les ouvre.

| Dans l'énoncé | Ici |
|---|---|
| règles de ménage | `tidy-rules.sql` |
| la commande `tidy` | `src/main/scala/com/christmastown/registry/Tidy.scala` |
| la commande `verify` | `src/main/scala/com/christmastown/registry/Verify.scala` |
| le juge d'Alberon | `src/test/scala/com/christmastown/registry/JudgeSuite.scala` |
