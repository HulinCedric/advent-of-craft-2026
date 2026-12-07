# Leak Alerts (C#)

**Requires / Nécessite:** .NET 10 SDK

```bash
dotnet test
```

The service lives in `src/LeakAlerts.cs`. / Le service vit dans `src/LeakAlerts.cs`.

| Java | C# |
|------|----|
| `LeakAlerts`, `alertsFor`, `nightCoverage` | `LeakAlerts`, `AlertsFor`, `NightCoverage` |
| `ReadingStore`, `Pager` | `IReadingStore`, `IPager` |
| `Clock` (solution) | `TimeProvider` (solution) |
