# Jour 18 : Faire le ménage dans le registre des cheminées

Le registre contient 1 175 doublons. Écrire une requête qui supprime 1 175 lignes, c'est assez simple.
Comment savoir si ce sont les bonnes ?

## Avant d'écrire la moindre requête

Ouvrez `data/registry.db` dans un éditeur SQL. Voici quatre lignes de la table `chimney`. Lesquelles supprimeriez-vous ?

| id | address | flue | status | surveyed_in |
|---:|---|---|---|---:|
| 115 | 1 Rue du Four, Porto | A | ACTIVE | 2009 |
| 116 | 1 Rue du Four, Porto | B | ACTIVE | 1993 |
| 23 | 1 Rue des Lilas, Quebec | A | BRICKED | 2013 |
| 202394 | 1 Rue des Lilas, Quebec | A | BRICKED | 2009 |

Si vous travaillez avec un agent, demandez-lui de vous aider à comprendre les chiffres. Puis essayez d'expliquer
à Alberon, avec vos mots, **pourquoi vous supprimeriez la ligne 202394 et garderiez la 116**.

## Étape 1 : c'est quoi, un doublon ?

Disons qu'on garde une ligne par adresse. Mettez cette règle dans `tidy-rules.sql` et lancez un essai à blanc
(`node registry.ts tidy --dry-run` en TypeScript).

```sql
-- rule: duplicates (same address)
SELECT id FROM (
  SELECT id, ROW_NUMBER() OVER (PARTITION BY address ORDER BY id) AS n
  FROM chimney WHERE deleted_at IS NULL
) WHERE n > 1;
```

```text
  duplicates (same address)                           -3,568
      #116  1 Rue du Four, Porto  flue B  ACTIVE   (stays at this address: flue A)
```

Tiens, notre maison de Porto. La requête garde le conduit A et supprime le B. Même toit, deux conduits différents.
À l'échelle du registre, on vient de perdre 2 393 vraies cheminées. Heureusement que c'était un essai à blanc.

À Québec, les deux lignes désignent le conduit A. On peut en supprimer une. L'autre sert à prévenir le Père Noël que la cheminée est murée.

On regroupe donc les lignes par **adresse et par conduit**. On sait maintenant lesquelles désignent la même cheminée.
Mais quel relevé garde-t-on ?

À Québec, le plus petit identifiant tombe par chance sur le relevé le plus récent. Regardez maintenant le 1 North Road à Cracovie :

| id | flue | surveyed_in |
|---:|---|---:|
| 285 | A | 1998 |
| 202395 | A | 2009 |

Avec le plus petit identifiant, on perd le relevé de 2009. **L'identifiant distingue deux lignes. Il ne date pas le relevé.**
Deux insertions peuvent se faire en parallèle et un vieux relevé peut recevoir un nouvel identifiant lors d'un import.
Gardons donc le relevé le plus récent. À année égale, l'identifiant sert juste à faire le même choix à chaque exécution.

```sql
-- rule: duplicates (same address + same flue)
SELECT id FROM (
  SELECT id, ROW_NUMBER() OVER (PARTITION BY address, flue ORDER BY surveyed_in DESC, id) AS n
  FROM chimney WHERE deleted_at IS NULL
) WHERE n > 1;
```

Relancez l'essai à blanc. Cette fois, regardez ce qui reste.

```text
  duplicates (same address + same flue)               -1,175
      #285  1 North Road, Krakow  flue A  ACTIVE   (stays at this address: flue A)
```

Les tests d'Alberon passent avec les deux tris. Sauriez-vous expliquer pourquoi on garde le relevé de 2009 à Cracovie et on le supprime à Québec ?

## Étape 2 : et si on s'était trompé ?

Avant de lancer `tidy`, regardez ce que la commande fait de ces 1 175 identifiants :

```ts
const del = db.prepare("DELETE FROM chimney WHERE id = ?");
```

Vous vous souvenez du `WHERE deleted_at IS NULL` ? Le calcul des tournées ignore déjà les lignes marquées comme supprimées.
On peut donc les laisser dans le registre et leur donner à toutes le même identifiant d'exécution.

```ts
  const run = `tidy-${new Date().toISOString()}`;
  const mark = db.prepare("UPDATE chimney SET deleted_at = ? WHERE id = ? AND deleted_at IS NULL");
```

Relevez l'heure **une seule fois**, avant la boucle. Même si vous changez de seconde en cours de route,
vous pourrez annuler toute l'opération en une seule requête.

## Étape 3 : le traîneau passera ce soir ?

```sh
node registry.ts tidy
node registry.ts verify --restore-check
npm test
```

Les dix tournées passent et il ne reste plus un seul doublon. Le contrôle de restauration confirme que toutes les lignes d'origine sont encore là.

Vous voulez voir ce que détecte le juge ? Remettez la règle qui ne tient compte que de l'adresse et lancez `npm test`.
Le test des tournées passe au rouge. Celui de la restauration reste vert. On peut réparer les dégâts, mais il manque
toujours une cheminée à Porto. Remettez `flue` dans la requête avant de continuer.

## Pour aller plus loin

Alberon vous appelle. Il veut récupérer le registre de la nuit dernière. Vous tapez quoi ?

Remettez `deleted_at` à `NULL` pour les seules lignes de cette exécution. Sans argument, la commande `undo` ci-dessous annule la dernière.

```ts
  const result = db.prepare("UPDATE chimney SET deleted_at = NULL WHERE deleted_at = ?").run(target);
```

```sh
node registry.ts undo
node registry.ts verify
```

Pour une fois, ça fait plaisir de revoir les 1 175 doublons :

```text
duplicates left (same address + same flue): 1,175
```

Relancez `node registry.ts tidy` pour que le registre soit prêt ce soir.

## Le code final

Gardez la règle de l'étape 1. Voici les changements dans `src/tidy.ts` et `registry.ts`.

```ts
export function applyTidy(db: DatabaseSync, ids: number[]): string {
  const run = `tidy-${new Date().toISOString()}`;
  const mark = db.prepare("UPDATE chimney SET deleted_at = ? WHERE id = ? AND deleted_at IS NULL");
  db.exec("BEGIN");
  for (const id of ids) mark.run(run, id);
  db.exec("COMMIT");
  console.log(`tidied ${count(ids.length)} chimneys (run ${run})`);
  console.log(`undo with: node registry.ts undo ${run}`);
  return run;
}

export function undoTidy(db: DatabaseSync, run?: string): void {
  const target =
    run ?? (db.prepare("SELECT MAX(deleted_at) AS run FROM chimney").get() as { run: string | null }).run;
  if (!target) {
    console.log("Nothing to undo.");
    return;
  }
  const result = db.prepare("UPDATE chimney SET deleted_at = NULL WHERE deleted_at = ?").run(target);
  console.log(`undid ${target}: ${count(Number(result.changes))} chimneys are back`);
}
```

Dans `registry.ts`, ajoutez `undoTidy` à l'import et traitez la commande `undo` dans le `switch` :

```ts
import { tidy, undoTidy } from "./src/tidy.ts";
```

```ts
    case "undo": {
      const db = openRegistry();
      undoTidy(db, rest[0]);
      db.close();
      return 0;
    }
```

[Java](../../solutions/day18/java/) · [C#](../../solutions/day18/csharp/) · [Kotlin](../../solutions/day18/kotlin/) · [TypeScript](../../solutions/day18/typescript/) ·
[Python](../../solutions/day18/python/) · [Rust](../../solutions/day18/rust/) · [Scala](../../solutions/day18/scala/)

## Partagez votre expérience

- Quelle ligne vous a fait hésiter ?
- À quel moment vous êtes-vous dit « J'y vais, je lance `tidy` » ?
- Si vous avez travaillé avec un agent, qu'avez-vous eu besoin de vérifier vous-même ?

## À retenir

- Une requête peut sembler juste et pourtant se tromper de lignes, même quand les chiffres sont bons.
- Avant de supprimer quoi que ce soit, regardez ce qui disparaît et ce qui reste. Savez-vous expliquer pourquoi ?
- Prévoyez comment revenir en arrière avant de lancer l'opération.
- Rejouez les tournées, puis essayez d'annuler l'opération. Ce sont deux vérifications différentes.
