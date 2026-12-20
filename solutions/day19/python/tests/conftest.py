import os
from threading import Thread

import pytest

from control_center.server import create_server


@pytest.fixture(scope="session")
def base_url():
    # CI tests what we ship; locally the dev server is quicker to work with.
    server = create_server(port=0, dev="CI" not in os.environ)
    Thread(target=server.serve_forever, daemon=True).start()
    yield f"http://localhost:{server.port}"
    server.shutdown()
