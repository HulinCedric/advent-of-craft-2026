#!/bin/bash
# Compiles the project (Maven). Run from this folder.
cd "$(dirname "$0")" && mvn -q -DskipTests compile
