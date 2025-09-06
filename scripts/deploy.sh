#!/bin/bash

# ShopSphere Backend Deployment Script
# Author: Sandeep Dave
# Date: September 2025

set -e

echo "==================================="
echo "ShopSphere Backend Deployment"
echo "==================================="

# Configuration
APP_NAME="shopsphere-backend"
JAR_NAME="shopsphere-backend-1.0.0.jar"
DEPLOY_DIR="/opt/shopsphere"
SERVICE_NAME="shopsphere-backend"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Logging function
log() {
    echo -e "${GREEN}[$(date +'%Y-%m-%d %H:%M:%S')] $1${NC}"
}

warning() {
    echo -e "${YELLOW}[WARNING] $1${NC}"
}

error() {
    echo -e "${RED}[ERROR] $1${NC}"
    exit 1
}

# Check if running as root
if [[ $EUID -eq 0 ]]; then
   error "This script should not be run as root for security reasons"
fi

# Check Java installation
log "Checking Java installation..."
if ! command -v java &> /dev/null; then
    error "Java is not installed. Please install Java 17 or higher."
fi

JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | sed '/^1\./s///' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    error "Java 17 or higher is required. Current version: $JAVA_VERSION"
fi

log "Java version check passed: $JAVA_VERSION"

# Build application
log "Building application..."
if [ -f "mvnw" ]; then
    ./mvnw clean package -DskipTests
else
    mvn clean package -DskipTests
fi

# Check if JAR file exists
if [ ! -f "target/$JAR_NAME" ]; then
    error "JAR file not found: target/$JAR_NAME"
fi

log "Build completed successfully"

# Create deployment directory
log "Creating deployment directory..."
sudo mkdir -p $DEPLOY_DIR
sudo mkdir -p $DEPLOY_DIR/logs
sudo mkdir -p $DEPLOY_DIR/config

# Copy JAR file
log "Copying JAR file..."
sudo cp target/$JAR_NAME $DEPLOY_DIR/

# Copy configuration files
log "Copying configuration files..."
if [ -f "src/main/resources/application.properties" ]; then
    sudo cp src/main/resources/application.properties $DEPLOY_DIR/config/
fi

# Create service user if it doesn't exist
if ! id "$SERVICE_NAME" &>/dev/null; then
    log "Creating service user..."
    sudo useradd -r -s /bin/false $SERVICE_NAME
fi

# Set ownership and permissions
log "Setting permissions..."
sudo chown -R $SERVICE_NAME:$SERVICE_NAME $DEPLOY_DIR
sudo chmod +x $DEPLOY_DIR/$JAR_NAME

# Create systemd service file
log "Creating systemd service..."
sudo tee /etc/systemd/system/$SERVICE_NAME.service > /dev/null <<EOF
[Unit]
Description=ShopSphere Backend Application
After=network.target mysql.service redis.service

[Service]
Type=simple
User=$SERVICE_NAME
Group=$SERVICE_NAME
ExecStart=/usr/bin/java -jar $DEPLOY_DIR/$JAR_NAME --spring.config.location=$DEPLOY_DIR/config/application.properties
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal
WorkingDirectory=$DEPLOY_DIR

[Install]
WantedBy=multi-user.target
EOF

# Reload systemd and enable service
log "Enabling service..."
sudo systemctl daemon-reload
sudo systemctl enable $SERVICE_NAME

# Start service
log "Starting service..."
sudo systemctl restart $SERVICE_NAME

# Check service status
sleep 5
if sudo systemctl is-active --quiet $SERVICE_NAME; then
    log "Deployment completed successfully!"
    log "Service is running on port 8080"
    log "Health check: curl http://localhost:8080/actuator/health"
    log "API Documentation: http://localhost:8080/swagger-ui.html"
else
    error "Service failed to start. Check logs: sudo journalctl -u $SERVICE_NAME -f"
fi

log "==================================="
log "Deployment Summary:"
log "- Application: $APP_NAME"
log "- Version: 1.0.0"
log "- Deploy Directory: $DEPLOY_DIR"
log "- Service: $SERVICE_NAME"
log "- Port: 8080"
log "==================================="
