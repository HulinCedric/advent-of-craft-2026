# Port TypeScript

Prérequis :
- Node.js 24+
- npm

Depuis `exercises/day21/typescript/` :

```powershell
npm ci
npm test
npm run build
npm start
```

Le serveur de démonstration expose `POST /distribution`, par exemple :

```json
{"availableLitres":30}
```

Correspondance des concepts :
- C# `IDistributeWater` -> TypeScript `DistributeWater`
- C# `IZoneRepository` -> TypeScript `ZoneRepository`
- C# `IValveController` -> TypeScript `ValveController`
- C# `IDashboardNotifier` -> TypeScript `DashboardNotifier`
- C# `DistributionRule` -> TypeScript `DistributionRule`

SQLite est fourni par le module `node:sqlite` de Node.js ; aucune installation séparée n'est nécessaire.

Organisation du code :
- `src/domain` : modèle et règle de répartition de la distribution d'eau
- `src/application` : cas d'utilisation et ports
- `src/api` : route HTTP Express
- `src/infrastructure` : SQLite, vannes et adaptateur du tableau de bord
- `src/dashboard/domain` : politique de notification du tableau de bord
- `test/architecture.test.ts` : dépendances vérifiées par la suite
