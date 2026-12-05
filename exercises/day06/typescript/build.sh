#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
npm ci --no-audit --no-fund && npm run build
