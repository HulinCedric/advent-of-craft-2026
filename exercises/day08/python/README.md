# Leak Alerts (Python)

**Requires / Nécessite :** Python 3.10+ and pip.

```shell
python -m pip install -e ".[test]"
python -m pytest
```

| Java | Python |
|---|---|
| `LeakAlerts.alertsFor`, `nightCoverage` | `LeakAlerts.alerts_for`, `night_coverage` in `leak_alerts.py` |
| `ReadingStore`, `Pager` | `readings()`, `pager(key, alert)` |
