#!/bin/bash
# Build Dockerfiles for services specified in the SERVICES array
set -e

SERVICES_DIR="$(dirname "$0")/../services"
BUILT_IMAGES=()

# Define which services to build
SERVICES=(
    "discoveryservice"
    "apigateway"
    "authservice"
    "usermanagementservice"
    # "vehicleservice"
)

echo "🚀 Building services: ${SERVICES[*]}"

for service in "${SERVICES[@]}"; do
    SERVICE_DIR="$SERVICES_DIR/$service"
    
    # Check if service directory exists
    if [ ! -d "$SERVICE_DIR" ]; then
        echo "❌ Error: Service '$service' not found in $SERVICES_DIR"
        echo "Available services:"
        for dir in "$SERVICES_DIR"/*/ ; do
            if [ -f "$dir/Dockerfile" ]; then
                echo "  - $(basename "$dir")"
            fi
        done
        exit 1
    fi
    
    # Check if Dockerfile exists
    if [ ! -f "$SERVICE_DIR/Dockerfile" ]; then
        echo "❌ Error: No Dockerfile found for service '$service'"
        exit 1
    fi
    
    echo "Building Docker image for $service..."
    docker build -t "$service:latest" "$SERVICE_DIR"
    BUILT_IMAGES+=("$service:latest")
done

echo ""
echo "=== Docker images built successfully ==="
for image in "${BUILT_IMAGES[@]}"; do
    echo "✅ $image"
done
echo "Total images built: ${#BUILT_IMAGES[@]}"