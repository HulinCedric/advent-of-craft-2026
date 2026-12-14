import sqlite3
from contextlib import closing

from fastapi.testclient import TestClient

from town_xmas.main import create_app


def test_allocates_water_and_notifies_the_dashboard(tmp_path, capsys):
    database_path = tmp_path / "xmas-town.db"
    client = TestClient(create_app(database_path))

    with client:
        response = client.post(
            "/distribution",
            json={"availableLitres": 30},
        )

    assert response.status_code == 200
    assert response.json() == [
        {
            "zoneId": "network-repair",
            "zoneName": "Atelier de réparation du réseau",
            "litres": 20,
            "priority": 1,
        },
        {
            "zoneId": "decorations",
            "zoneName": "Atelier de décorations",
            "litres": 10,
            "priority": 0,
        },
    ]

    with closing(sqlite3.connect(database_path)) as connection:
        saved_allocations = connection.execute(
            "SELECT zone_id, litres FROM allocations ORDER BY id"
        ).fetchall()

    assert saved_allocations == [
        ("network-repair", 20),
        ("decorations", 10),
    ]

    output = capsys.readouterr().out
    assert "Vanne ouverte pour Atelier de réparation du réseau : 20 L" in output
    assert "Vanne ouverte pour Atelier de décorations : 10 L" in output
    assert "Tableau de bord mis à jour : 2 zones alimentées." in output
