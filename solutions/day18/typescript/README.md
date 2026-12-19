# Chimney Registry (TypeScript)

**Requirements:** Node.js 24 or later (`node -v`). It runs the TypeScript files directly and ships SQLite
(`node:sqlite`): nothing native to install.

```
npm install
node registry.ts seed                    # rebuild last night's registry and tonight's routes in data/
node registry.ts verify                  # replay tonight's sleigh routes
node registry.ts tidy --dry-run          # what the rules in tidy-rules.sql would remove
node registry.ts tidy                    # apply them (soft delete, prints the run id)
node registry.ts undo [<run>]            # bring back the rows of one tidy (default: the latest)
node registry.ts verify --restore-check  # routes, and can last night's registry be brought back?
npm test                                 # Alberon's judge, on a fresh registry
```

Run from this folder. `seed` overwrites `data/` (git-ignored): run it again whenever you want last night's registry
back. The registry is `data/registry.db` (table `chimney`), the routes are `data/routes.db` (table `stop`).
Any SQLite client opens them.

| In the brief | Here |
|---|---|
| tidy rules | `tidy-rules.sql` |
| the `tidy` command | `src/tidy.ts` |
| the `verify` command | `src/verify.ts` |
| Alberon's judge | `test/judge.test.ts` |

---

**Prérequis :** Node.js 24 ou plus récent (`node -v`). Il exécute directement les fichiers TypeScript et embarque
SQLite (`node:sqlite`) : rien de natif à installer.

```
npm install
node registry.ts seed                    # reconstruit le registre de la nuit dernière et les tournées de ce soir dans data/
node registry.ts verify                  # rejoue les tournées du traîneau de ce soir
node registry.ts tidy --dry-run          # ce que les règles de tidy-rules.sql supprimeraient
node registry.ts tidy                    # les appliquer (suppression logique, affiche l'id du passage)
node registry.ts undo [<run>]            # ramène les lignes d'un passage (par défaut : le dernier)
node registry.ts verify --restore-check  # les tournées, et peut-on retrouver le registre de la nuit dernière ?
npm test                                 # le juge d'Alberon, sur un registre neuf
```

À lancer depuis ce dossier. `seed` écrase `data/` (ignoré par git) : relance-le dès que tu veux retrouver le registre
de la nuit dernière. Le registre est `data/registry.db` (table `chimney`), les tournées `data/routes.db`
(table `stop`). N'importe quel client SQLite les ouvre.

| Dans l'énoncé | Ici |
|---|---|
| règles de ménage | `tidy-rules.sql` |
| la commande `tidy` | `src/tidy.ts` |
| la commande `verify` | `src/verify.ts` |
| le juge d'Alberon | `test/judge.test.ts` |
