#!/bin/sh
set -eu

: "${WORKSPACE:?Jenkins workspace is required}"
: "${IMAGE_NAMESPACE:?ECR image namespace is required}"
: "${IMAGE_TAG:?Image tag is required}"

mkdir -p "$WORKSPACE/.trivy-cache"

for repository in \
    auth-service customer-service product-service order-service \
    inventory-service purchasing-service billing-service pricing-service \
    contract-service api-gateway careflow-frontend
do
    image="$IMAGE_NAMESPACE/$repository:$IMAGE_TAG"
    echo "Scanning $image"
    docker run --rm \
        --volume /var/run/docker.sock:/var/run/docker.sock \
        --volume "$WORKSPACE/.trivy-cache:/root/.cache/" \
        aquasec/trivy:0.77.0 \
        image --scanners vuln,secret --exit-code 1 \
        --severity HIGH,CRITICAL "$image"
done
