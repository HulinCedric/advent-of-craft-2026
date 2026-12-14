# Port Kotlin

Prérequis :
- JDK 21+
- Gradle est fourni par le wrapper

Depuis `exercises/day15/kotlin/` :

```powershell
.\gradlew.bat test
.\gradlew.bat bootRun
```

Sur macOS ou Linux, utilisez `./gradlew` à la place de `gradlew.bat`.

Correspondance des concepts :
- Java `DistributeWater` -> Kotlin `DistributeWater`
- Java `ZoneRepository` -> Kotlin `ZoneRepository`
- Java `ValveController` -> Kotlin `ValveController`
- Java `DashboardNotifier` -> Kotlin `DashboardNotifier`
- Java `DistributionRule` -> Kotlin `DistributionRule`

L'API de démonstration expose `POST /distribution`, par exemple :

```json
{"availableLitres":30}
```
