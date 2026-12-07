#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
# First interpreter that runs Python 3.10+ (on Windows, python3 is often a Store stub).
for PY in python3 python py; do "$PY" -c 'import sys; sys.exit(sys.version_info < (3, 10))' 2>/dev/null && break; PY=; done
[ -n "$PY" ] || { echo "Python 3.10+ not found (tried python3, python, py)" >&2; exit 1; }
"$PY" -m py_compile main.py roster.py ration_calculator.py
