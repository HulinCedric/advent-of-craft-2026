#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
exec dotnet src/Water/bin/Debug/net10.0/Water.dll "$@"
