# Solution TypeScript

Prérequis :
- Node.js 24+
- npm

Depuis `solutions/day21/typescript/` :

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
- C# `AllocationNotificationPolicy` -> TypeScript `AllocationNotificationPolicy`

SQLite est fourni par le module `node:sqlite` de Node.js ; aucune installation séparée n'est nécessaire.

Le domaine du tableau de bord utilise `ZoneSupply`, un modèle local.
`src/dashboard/adapters/consoleDashboardNotifier.ts` traduit `WaterAllocation` vers `ZoneSupply` à la frontière du contexte.
