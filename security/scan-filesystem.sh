#!/bin/sh
set -eu

docker run --rm \
    --volume "$WORKSPACE:/repo:ro" \
    zricethezav/gitleaks:v8.30.1 \
    git --redact --gitleaks-ignore-path /repo/.gitleaksignore /repo

MAVEN_CACHE="${HOME}/.m2"
if [ ! -d "$MAVEN_CACHE/repository" ]; then
    echo "Maven dependency cache not found at $MAVEN_CACHE/repository" >&2
    exit 1
fi

docker run --rm \
    --volume "$WORKSPACE:/repo:ro" \
    --volume "$MAVEN_CACHE:/root/.m2:ro" \
    aquasec/trivy:0.77.0 \
    fs --scanners vuln,misconfig,secret \
    --exit-code 1 --severity HIGH,CRITICAL \
    --skip-dirs /repo/.git /repo
