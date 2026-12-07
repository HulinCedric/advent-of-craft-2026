# Leak Alerts (Scala)

**Requires / Nécessite :** JDK 21+, sbt 2.x.

```shell
sbt test
```

| Java | Scala |
|---|---|
| `LeakAlerts.alertsFor`, `nightCoverage` | `LeakAlerts.alertsFor`, `nightCoverage` in `src/main/scala/LeakAlerts.scala` |
| `ReadingStore`, `Pager` | `() => List[Reading]`, `(String, Alert) => Unit` |
