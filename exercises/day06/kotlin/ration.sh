#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
exec java -jar build/libs/ration.jar "$@"
