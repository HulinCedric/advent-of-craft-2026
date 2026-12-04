# Toy Workshop Quota (SWI-Prolog)

**Requires / Nécessite :** [SWI-Prolog](https://www.swi-prolog.org/download/stable) with `swipl` on your PATH. PlUnit is included. / `swipl` doit être accessible dans le terminal. PlUnit est fourni.

Open this folder in VS Code and run the tests in its terminal. No extension needed. / Ouvrez ce dossier dans VS Code et lancez les tests dans son terminal. Aucune extension nécessaire.

```sh
swipl -s workshop_quota_tests.pl -g run_tests -t halt
```

Tests: `workshop_quota_tests.pl`. Report / Bilan : `workshops_under_quota/2` in / dans `workshop_quota.pl`.

**Try a query / Essayez une requête.** Start / Lancez `swipl -s workshop_quota.pl`. At the `?-` prompt, type this line, including the final dot. / À l’invite `?-`, saisissez cette ligne, point final compris.

```prolog
workshops_under_quota([adjustment('Doll Shop', 30)], Workshops).
```

`Workshops` is a variable: Prolog displays its value. / `Workshops` est une variable : Prolog affiche sa valeur. Exit / Quittez avec `halt.`
