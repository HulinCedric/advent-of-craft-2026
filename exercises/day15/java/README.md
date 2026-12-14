# Java port

Prerequisites:
- JDK 21
- Maven 3.9+

From `exercises/day15/java/`:

```powershell
mvn test
mvn spring-boot:run
```

Identifier mapping:
- C# `IDistributeWater` -> Java `DistributeWater`
- C# `IZoneRepository` -> Java `ZoneRepository`
- C# `IValveController` -> Java `ValveController`
- C# `IDashboardNotifier` -> Java `DashboardNotifier`
- C# `DistributionRule` -> Java `DistributionRule`

The demo API exposes `POST /distribution`, for example:

```json
{"availableLitres":30}
```
