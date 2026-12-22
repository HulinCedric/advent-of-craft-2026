# Solution Kotlin

Prérequis :
- JDK 21+
- Gradle est fourni par le wrapper

Depuis `solutions/day21/kotlin/` :

```powershell
.\gradlew.bat test
.\gradlew.bat bootRun
```

Sur macOS ou Linux, utilisez `./gradlew` à la place de `gradlew.bat`.

Correspondance des concepts :
- C# `IDistributeWater.ExecuteAsync` -> Kotlin `DistributeWater.execute`
- C# `IAllocationRepository` et `IZoneRepository` -> Kotlin `ZoneRepository`
- C# `IValveController` -> Kotlin `ValveController`
- C# `IDashboardNotifier` -> Kotlin `DashboardNotifier`
- C# `DistributionRule.Plan` -> Kotlin `DistributionRule.plan`

L'API de démonstration expose `POST /distribution`, par exemple :

```json
{"availableLitres":30}
```
