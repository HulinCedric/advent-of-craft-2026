# Port Python

Prérequis :
- Python 3.12+
- [uv](https://docs.astral.sh/uv/)

Depuis `exercises/day15/python/` :

```powershell
uv sync
uv run pytest
uv run python -m uvicorn town_xmas.main:create_app --factory --reload
```

Correspondance des concepts :
- C# `IDistributeWater` -> Python `DistributeWater`
- C# `IZoneRepository` -> Python `ZoneRepository`
- C# `IValveController` -> Python `ValveController`
- C# `IDashboardNotifier` -> Python `DashboardNotifier`
- C# `DistributionRule` -> Python `town_xmas.domain.distribution_rule.plan`

L'API de démonstration expose `POST /distribution`, par exemple :

```json
{"availableLitres":30}
```
