#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
exec ./target/debug/workshop-water "$@"
