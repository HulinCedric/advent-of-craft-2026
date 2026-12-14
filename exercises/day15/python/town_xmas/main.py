from pathlib import Path

from fastapi import FastAPI

from town_xmas.api.distribution_endpoint import create_distribution_router
from town_xmas.application.distribute_water_service import DistributeWaterService
from town_xmas.infrastructure.console_dashboard_notifier import (
    ConsoleDashboardNotifier,
)
from town_xmas.infrastructure.console_valve_controller import ConsoleValveController
from town_xmas.infrastructure.database import initialize_database
from town_xmas.infrastructure.sql_zone_repository import SqlZoneRepository


def create_app(database_path: str | Path = "xmas-town.db") -> FastAPI:
    initialize_database(database_path)

    zones = SqlZoneRepository(database_path)
    use_case = DistributeWaterService(
        zones,
        ConsoleValveController(),
        ConsoleDashboardNotifier(),
    )

    app = FastAPI(title="Xmas Town water distribution")
    app.include_router(create_distribution_router(use_case))
    return app
