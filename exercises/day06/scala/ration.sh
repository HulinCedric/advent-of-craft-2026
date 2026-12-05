#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
exec java -cp "$(cat target/ration.classpath)" Main "$@"
