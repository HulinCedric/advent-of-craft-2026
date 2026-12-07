#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
mkdir -p target
rm -f target/ration.classpath
case "$OSTYPE" in
  msys*|cygwin*) cmd.exe //c sbt.bat --batch prepareCli ;;
  *) sbt --batch prepareCli ;;
esac
test -s target/ration.classpath
