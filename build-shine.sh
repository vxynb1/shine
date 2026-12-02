#!/usr/bin/env bash
set -euo pipefail

chmod +x ./gradlew
./gradlew clean build
echo "Built JARs in build/libs/:"
ls -lh build/libs/shine-client-*.jar
