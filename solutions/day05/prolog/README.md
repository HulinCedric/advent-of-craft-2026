# Toy Workshop Quota (SWI-Prolog)

Reference solution / Solution de référence. **Requires / Nécessite :** SWI-Prolog with PlUnit / SWI-Prolog avec PlUnit.

```sh
swipl -s workshop_quota_tests.pl -g run_tests -t halt
```

Tests: `workshop_quota_tests.pl`. Report / Bilan : `workshops_under_quota/2` in / dans `workshop_quota.pl`. An `adjustment(Workshop, Units)` term represents one signed entry. / Le terme `adjustment(Workshop, Units)` représente une écriture en unités signées.
