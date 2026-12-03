# TypeScript — Mesurer la performance du rapport des stations

**Prérequis :** Node.js 24+ et npm.

Depuis ce dossier, installez les dépendances et lancez les tests :

```bash
npm ci
npm test
npm run build
```

## Mesurer la baseline

Lancez les trois volumes :

```bash
npm run measure -- 10
npm run measure -- 100
npm run measure -- 1000
```

Chaque exécution produit dix durées, leur médiane et les compteurs du repository.
Conservez les trois sorties avant toute modification.

## Vérifier après la correction

Relancez les mêmes commandes. Pour chaque rapport, attendez :

- `GetAllCalls: 1`
- `Single measurement calls: 0`
- `Batch measurement calls: 1`

## Benchmark optionnel

Pour une mesure supplémentaire avec les outils de performance de Node.js :

```bash
npm run benchmark
```

Le benchmark compare les rapports de 10, 100 et 1 000 stations.
