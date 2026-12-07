#!/bin/bash
# Usage: ./ration.sh <elf name> <workshop stock in litres>
# Runs the compiled program (build it first with ./build.sh).
cd "$(dirname "$0")" && java -cp target/classes com.christmastown.water.Main "$@"
