#!/bin/sh
set -eu

docker run --rm \
    --volume "$WORKSPACE:/repo:ro" \
    zricethezav/gitleaks:v8.30.1 \
    git --redact /repo

docker run --rm \
    --volume "$WORKSPACE:/repo:ro" \
    aquasec/trivy:0.77.0 \
    fs --scanners vuln,misconfig,secret \
    --exit-code 1 --severity HIGH,CRITICAL \
    --skip-dirs /repo/.git /repo
