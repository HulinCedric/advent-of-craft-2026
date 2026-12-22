# Java port

Prerequisites:
- JDK 21
- Maven 3.9+

From `solutions/day21/java/`:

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
- C# `ZonePriority` -> Java `ZonePriority`
- C# `WaterAllocation` -> Java `WaterAllocation`
- C# `AllocationNotificationPolicy` -> Java `AllocationNotificationPolicy`
- C# `ZonePriority` -> Java `ZonePriority`
- C# `WaterAllocation` -> Java `WaterAllocation`
- C# `AllocationNotificationPolicy` -> Java `AllocationNotificationPolicy`

The demo API exposes `POST /distribution`, for example:

```json
{"availableLitres":30}
```

This solution uses ArchUnit for the existing water boundaries and the new dashboard
isolation rules. The visible notification output remains unchanged.

The architecture rules use ArchUnit. The starting suite contains the existing water
distribution boundaries and passes; the dashboard boundary is the rule you add.
