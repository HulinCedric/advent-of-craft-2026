# Port C#

Prérequis :
- SDK .NET 10

Depuis `exercises/day21/csharp/` :

```powershell
dotnet test XmasTown.sln
dotnet run --project src/XmasTown.Api
```

L’API de démonstration écoute sur `http://localhost:5291` et expose `POST /distribution`. Deux façons de l’appeler :
- Swagger UI : `http://localhost:5291/swagger` (ouvert par `dotnet run`, en environnement de développement)
- [`src/XmasTown.Api/distribution.http`](src/XmasTown.Api/distribution.http) (VS Code avec REST Client, Rider, Visual Studio)

Corps de la requête :

```json
{"availableLitres":30}
```

Organisation du code (un projet par couche et par contexte, dans `src/`) :
- Distribution d’eau :
  - `XmasTown.WaterDistribution.Domain` : modèle, règle de répartition et `SecondaryPorts` (lecture des zones, sauvegarde des allocations, vannes, tableau de bord)
  - `XmasTown.WaterDistribution.Application` : cas d’usage et `PrimaryPorts`
  - `XmasTown.WaterDistribution.Interface` : route HTTP
  - `XmasTown.WaterDistribution.Persistence` : `SqlZoneRepository` lit les zones et `SqlAllocationRepository` enregistre les allocations, avec le même `WaterTownDbContext`
  - `XmasTown.WaterDistribution.ValveHandler` : `ConsoleValveHandler` implémente `IValveController`
- Tableau de bord :
  - `XmasTown.Dashboard.Domain` : politique de notification
  - `XmasTown.Dashboard.Adapters` : `ConsoleDashboardNotifier`, qui implémente le port `IDashboardNotifier` de la distribution d’eau
- `XmasTown.Api` : hôte, assemblage des composants et Swagger
- Tests d’architecture : `ArchUnitNET` (package `TngTech.ArchUnitNET.xUnit`) dans `tests/XmasTown.Tests/ArchitectureTests.cs`
