# Chimney Registry (Rust)

**Requirements:** Rust 1.88+ with cargo (`cargo --version`). SQLite is compiled in by the `rusqlite` crate
(`bundled`): it needs a C compiler, which a standard Rust install on Windows (MSVC), macOS or Linux already has.

```
cargo build
cargo run -q -- seed                    # rebuild last night's registry and tonight's routes in data/
cargo run -q -- verify                  # replay tonight's sleigh routes
cargo run -q -- tidy --dry-run          # what the rules in tidy-rules.sql would remove
cargo run -q -- tidy                    # apply them (soft delete, prints the run id)
cargo run -q -- undo [<run>]            # bring back the rows of one tidy (default: the latest)
cargo run -q -- verify --restore-check  # routes, and can last night's registry be brought back?
cargo test                              # Alberon's judge, on a fresh registry
```

Run from this folder (the one with `tidy-rules.sql`): the CLI reads `tidy-rules.sql` and writes `data/` in the
folder you run it from. `seed` overwrites `data/` (git-ignored): run it again whenever you want last night's registry
back. The registry is `data/registry.db` (table `chimney`), the routes are `data/routes.db` (table `stop`).
Any SQLite client opens them.

| In the brief | Here |
|---|---|
| tidy rules | `tidy-rules.sql` |
| the `tidy` command | `src/tidy.rs` |
| the `verify` command | `src/verify.rs` |
| Alberon's judge | `tests/judge.rs` |

---

**Prérequis :** Rust 1.88+ avec cargo (`cargo --version`). SQLite est compilé avec le crate `rusqlite` (`bundled`) :
il faut un compilateur C, déjà présent dans une installation Rust standard sous Windows (MSVC), macOS ou Linux.

```
cargo build
cargo run -q -- seed                    # reconstruit le registre de la nuit dernière et les tournées de ce soir dans data/
cargo run -q -- verify                  # rejoue les tournées du traîneau de ce soir
cargo run -q -- tidy --dry-run          # ce que les règles de tidy-rules.sql supprimeraient
cargo run -q -- tidy                    # les appliquer (suppression logique, affiche l'id du passage)
cargo run -q -- undo [<run>]            # ramène les lignes d'un passage (par défaut : le dernier)
cargo run -q -- verify --restore-check  # les tournées, et peut-on retrouver le registre de la nuit dernière ?
cargo test                              # le juge d'Alberon, sur un registre neuf
```

À lancer depuis ce dossier (celui qui contient `tidy-rules.sql`) : la CLI lit `tidy-rules.sql` et écrit `data/` dans
le dossier d'où vous la lancez. `seed` écrase `data/` (ignoré par git) : relancez-le dès que vous voulez retrouver le
registre de la nuit dernière. Le registre est `data/registry.db` (table `chimney`), les tournées `data/routes.db`
(table `stop`). N'importe quel client SQLite les ouvre.

| Dans l'énoncé | Ici |
|---|---|
| règles de ménage | `tidy-rules.sql` |
| la commande `tidy` | `src/tidy.rs` |
| la commande `verify` | `src/verify.rs` |
| le juge d'Alberon | `tests/judge.rs` |
