# Chimney Registry (C#)

**Requirements:** .NET SDK 10 (`dotnet --version`). SQLite comes as a NuGet package (`Microsoft.Data.Sqlite`):
nothing native to install.

```
dotnet build
dotnet run --project src/ChimneyRegistry -- seed                    # rebuild last night's registry and tonight's routes in data/
dotnet run --project src/ChimneyRegistry -- verify                  # replay tonight's sleigh routes
dotnet run --project src/ChimneyRegistry -- tidy --dry-run          # what the rules in tidy-rules.sql would remove
dotnet run --project src/ChimneyRegistry -- tidy                    # apply them (soft delete, prints the run id)
dotnet run --project src/ChimneyRegistry -- undo [<run>]            # bring back the rows of one tidy (default: the latest)
dotnet run --project src/ChimneyRegistry -- verify --restore-check  # routes, and can last night's registry be brought back?
dotnet test                                                         # Alberon's judge, on a fresh registry
```

Run from this folder (the one with `tidy-rules.sql`): the CLI reads `tidy-rules.sql` and writes `data/` in the
folder you run it from. `seed` overwrites `data/` (git-ignored): run it again whenever you want last night's registry
back. The registry is `data/registry.db` (table `chimney`), the routes are `data/routes.db` (table `stop`).
Any SQLite client opens them.

| In the brief | Here |
|---|---|
| tidy rules | `tidy-rules.sql` |
| the `tidy` command | `src/ChimneyRegistry/Tidy.cs` |
| the `verify` command | `src/ChimneyRegistry/Verify.cs` |
| Alberon's judge | `tests/ChimneyRegistry.Tests/JudgeTests.cs` |

---

**Prérequis :** SDK .NET 10 (`dotnet --version`). SQLite arrive en paquet NuGet (`Microsoft.Data.Sqlite`) : rien de
natif à installer.

```
dotnet build
dotnet run --project src/ChimneyRegistry -- seed                    # reconstruit le registre de la nuit dernière et les tournées de ce soir dans data/
dotnet run --project src/ChimneyRegistry -- verify                  # rejoue les tournées du traîneau de ce soir
dotnet run --project src/ChimneyRegistry -- tidy --dry-run          # ce que les règles de tidy-rules.sql supprimeraient
dotnet run --project src/ChimneyRegistry -- tidy                    # les appliquer (suppression logique, affiche l'id du passage)
dotnet run --project src/ChimneyRegistry -- undo [<run>]            # ramène les lignes d'un passage (par défaut : le dernier)
dotnet run --project src/ChimneyRegistry -- verify --restore-check  # les tournées, et peut-on retrouver le registre de la nuit dernière ?
dotnet test                                                         # le juge d'Alberon, sur un registre neuf
```

À lancer depuis ce dossier (celui qui contient `tidy-rules.sql`) : la CLI lit `tidy-rules.sql` et écrit `data/` dans
le dossier d'où tu la lances. `seed` écrase `data/` (ignoré par git) : relance-le dès que tu veux retrouver le registre
de la nuit dernière. Le registre est `data/registry.db` (table `chimney`), les tournées `data/routes.db`
(table `stop`). N'importe quel client SQLite les ouvre.

| Dans l'énoncé | Ici |
|---|---|
| règles de ménage | `tidy-rules.sql` |
| la commande `tidy` | `src/ChimneyRegistry/Tidy.cs` |
| la commande `verify` | `src/ChimneyRegistry/Verify.cs` |
| le juge d'Alberon | `tests/ChimneyRegistry.Tests/JudgeTests.cs` |
