# Port TypeScript

Prérequis :
- Node.js 24+
- npm

Depuis `exercises/day15/typescript/` :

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
