#!/bin/bash

# A SCRIPT TO BUILD AND DEPLOY SERVICE IMAGES TO ECR
# RUN FROM CRS-BACKEND FOLDER

set -e # Exit immediately if a command exits with a non-zero status.

# --- Configuration ---

# Update these to match your Terraform variables
AWS_REGION="us-east-1"
PROJECT_NAME="crs"
ENVIRONMENT="dev"

# general service
SERVICES=(
    # "apigateway"
    # "usermanagementservice"
    # "carrentalservice" 
    # "authservice"
    #  "discoveryservice"
    "vehicleservice"
    # "review-service"
)

# List of special cases where the ECR repo name should be different from the service directoryname

# Format: [service_dir]=ecr_repo_suffix
# Example: ["review-service"]="reviewservice"

# declare an associative array..
declare -A SPECIAL_CASE_SERVICES

# add special cases to the array
SPECIAL_CASE_SERVICES["review-service"]="reviewservice"

# SPECIAL_CASE_SERVICES["another-special"]="anotherspecial"

DEPLOY_LOG="devops/deployed_services_metadata.txt"

> "$DEPLOY_LOG" # Clear log at start

# Get AWS Account ID from the caller's identity
AWS_ACCOUNT_ID=$(aws sts get-caller-identity --query "Account" --output text)
if [ -z "$AWS_ACCOUNT_ID" ]; then
    echo "Error: Could not get AWS Account ID. Is AWS CLI configured correctly?"
    exit 1
fi

echo "Using AWS Account ID: $AWS_ACCOUNT_ID"

# Authenticate Docker to your ECR registry
aws ecr get-login-password --region $AWS_REGION | docker login --username AWS --password-stdin "$AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com"

# --- Build and Deploy Each Service Sequentially ---
for service in "${SERVICES[@]}"; do
    SERVICE_DIR="./services/$service"
    if [ ! -d "$SERVICE_DIR" ]; then
        echo "❌ Error: Service '$service' not found in ./services"
        continue
    fi
    if [ ! -f "$SERVICE_DIR/Dockerfile" ]; then
        echo "❌ Error: No Dockerfile found for service '$service'"
        continue
    fi
    echo "--- Building Docker image for $service ---"
    docker build -t "${service,,}:latest" "$SERVICE_DIR"
    # ${service,,} converts the service name to lowercase for the image name

    echo "--- Docker image for $service built successfully ---"

    LOCAL_IMAGE_NAME="${service,,}:latest"

    # Check if the service is a special case
    if [[ -n "${SPECIAL_CASE_SERVICES[$service]}" ]]; then
        ECR_REPO_NAME="${PROJECT_NAME}-${SPECIAL_CASE_SERVICES[$service]}"
    else
        ECR_REPO_NAME="${PROJECT_NAME}-${service}"
    fi
    ECR_REPO_URL="$AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/$ECR_REPO_NAME"

    echo "Tagging $LOCAL_IMAGE_NAME for ECR..."
    docker tag "$LOCAL_IMAGE_NAME" "$ECR_REPO_URL:latest"

    echo "Pushing $ECR_REPO_URL:latest to ECR..."
    docker push "$ECR_REPO_URL:latest"
    echo "✅ Pushed $service successfully."

    DEPLOY_TIME=$(date -u +"%Y-%m-%dT%H:%M:%SZ")
    echo "$service | $DEPLOY_TIME | $LOCAL_IMAGE_NAME | $ECR_REPO_URL:latest" >> "$DEPLOY_LOG"
done

echo "--- All services processed. Deployment metadata saved to $DEPLOY_LOG ---"
echo ""
