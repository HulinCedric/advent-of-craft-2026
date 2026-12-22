# Port Python

Prérequis :
- Python 3.14+
- [uv](https://docs.astral.sh/uv/)

Depuis `solutions/day21/python/` :

```powershell
uv sync
uv run pytest
```

Correspondance des concepts :
- C# `IDistributeWater` -> Python `DistributeWater`
- C# `IZoneRepository` -> Python `ZoneRepository`
- C# `IValveController` -> Python `ValveController`
- C# `IDashboardNotifier` -> Python `DashboardNotifier`
- C# `DistributionRule.Plan` -> Python `town_xmas.water_distribution.domain.distribution_rule.plan`
- C# `ZonePriority.RepairWorkshop` -> Python `ZonePriority.REPAIR_WORKSHOP`

Organisation du code :
- `town_xmas/water_distribution/` : domaine, application et ports de la distribution
- `town_xmas/dashboard/` : domaine et adaptateur des notifications
- `town_xmas/infrastructure/` : implémentations secondaires en mémoire

Les tests d'architecture utilisent l'AST Python : ils vérifient les couches existantes de la distribution d'eau.
