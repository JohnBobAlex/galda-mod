#!/usr/bin/env sh
set -eu
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle is not installed or is not on PATH. Install Gradle 8.x and JDK 17." >&2
  exit 1
fi
gradle --version
gradle clean build
echo "Build complete: build/libs/galda-1.4.0.jar"
