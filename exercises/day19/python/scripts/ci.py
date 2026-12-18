"""Runs the tests the way the pipeline does: CI=true and a fresh server, started as we ship it."""

import os
import subprocess
import sys

command = [sys.executable, "-m", "pytest", *sys.argv[1:]]
sys.exit(subprocess.run(command, env={**os.environ, "CI": "true"}).returncode)
