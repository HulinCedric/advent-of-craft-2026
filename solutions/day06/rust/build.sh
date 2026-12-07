#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
exec cargo build --locked --target-dir target
