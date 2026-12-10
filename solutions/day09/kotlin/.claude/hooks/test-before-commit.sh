#!/usr/bin/env bash
# docs/contributing.md: "Green before every commit."
# PreToolUse hook: when a shell command runs `git commit`, run the tests first and block the commit if they are red.
input=$(cat)
echo "$input" | grep -Eq '\bgit\b[^"]*\bcommit\b' || exit 0

cd "${CLAUDE_PROJECT_DIR:-.}" || exit 0
if ! output=$(./gradlew -q test 2>&1); then
  echo "Commit blocked: ./gradlew -q test is red (docs/contributing.md: green before every commit)." >&2
  echo "$output" | tail -n 30 >&2
  exit 2
fi
exit 0
