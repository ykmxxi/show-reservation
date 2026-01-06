#!/bin/bash

# Show Reservation - Monitoring Stack Start Script
# This script starts the monitoring stack (Prometheus, Grafana) along with MySQL

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

echo "=========================================="
echo "  Starting Monitoring Stack"
echo "=========================================="

cd "$PROJECT_DIR"

# Start Docker Compose services (MySQL, Prometheus, Grafana)
echo "Starting Docker Compose services..."
docker compose up -d

# Wait for services to be ready
echo "Waiting for services to be ready..."
sleep 5

# Check service status
echo ""
echo "Service Status:"
echo "----------------------------------------"
docker compose ps

echo ""
echo "=========================================="
echo "  Monitoring Stack Started Successfully"
echo "=========================================="
echo ""
echo "Access URLs:"
echo "  - Prometheus: http://localhost:9090"
echo "  - Grafana:    http://localhost:3000 (admin/admin)"
echo "  - MySQL:      localhost:3306"
echo ""
echo "Next steps:"
echo "  1. Start your Spring Boot application (./gradlew bootRun)"
echo "  2. Access Grafana at http://localhost:3000"
echo "  3. Check 'Show Reservation - Spring Boot Dashboard'"
echo ""
echo "To stop monitoring:"
echo "  docker compose down"
echo ""
