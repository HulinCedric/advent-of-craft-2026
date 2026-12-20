import logging
import os
import sys
from dataclasses import asdict
from pathlib import Path

from flask import Flask, abort, request
from werkzeug.serving import BaseWSGIServer, make_server

from control_center.archive import TownArchive
from control_center.systems import SYSTEMS

PUBLIC_DIR = Path(__file__).parents[2] / "public"


def create_app(*, dev: bool) -> Flask:
    app = Flask(__name__, static_folder=PUBLIC_DIR, static_url_path="")
    # In dev the archive index is built up front, so the first save doesn't keep us waiting.
    archive = TownArchive(indexed=dev)

    @app.get("/")
    def index():
        return app.send_static_file("index.html")

    @app.get("/api/systems")
    def list_systems():
        return [{**asdict(system), "notes": archive.notes_of(system.id)} for system in SYSTEMS]

    @app.put("/api/systems/<system_id>/notes")
    def save_notes(system_id: str):
        if all(system.id != system_id for system in SYSTEMS):
            abort(404)
        archive.write(system_id, request.get_json()["text"])
        return {"saved": True}

    return app


def create_server(*, port: int, dev: bool) -> BaseWSGIServer:
    logging.getLogger("werkzeug").setLevel(logging.ERROR)
    return make_server("localhost", port, create_app(dev=dev), threaded=True)


def main() -> None:
    dev = "--dev" in sys.argv
    server = create_server(port=int(os.environ.get("PORT", "3000")), dev=dev)
    print(f"Control Center on http://localhost:{server.port}{' (dev)' if dev else ''}", flush=True)
    server.serve_forever()
