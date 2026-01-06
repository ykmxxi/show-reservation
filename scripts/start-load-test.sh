#!/bin/bash

# Show Reservation - Load Test Environment Script
# This script starts the full stack (MySQL, App, Prometheus, Grafana) in Docker
# and optionally runs k6 load tests

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

print_header() {
    echo -e "${BLUE}"
    echo "╔══════════════════════════════════════════════════════════════╗"
    echo "║        Show Reservation - Load Test Environment              ║"
    echo "╚══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

print_usage() {
    echo "Usage: $0 [command] [options]"
    echo ""
    echo "Commands:"
    echo "  start     Start the full Docker stack (MySQL, App, Prometheus, Grafana)"
    echo "  stop      Stop all containers"
    echo "  restart   Restart all containers"
    echo "  logs      Show application logs"
    echo "  test      Run k6 load test (requires running stack)"
    echo "  status    Show container status"
    echo ""
    echo "Test Options (for 'test' command):"
    echo "  smoke     Run smoke test"
    echo "  load      Run load test"
    echo "  stress    Run stress test"
    echo "  spike     Run spike test"
    echo ""
    echo "Examples:"
    echo "  $0 start              # Start full stack"
    echo "  $0 test smoke         # Run smoke test"
    echo "  $0 test load          # Run load test"
    echo "  $0 stop               # Stop all containers"
}

wait_for_app() {
    echo -e "${YELLOW}Waiting for application to be healthy...${NC}"
    local max_attempts=60
    local attempt=1

    while [ $attempt -le $max_attempts ]; do
        if curl -s http://localhost:8080/actuator/health | grep -q '"status":"UP"'; then
            echo -e "${GREEN}Application is healthy!${NC}"
            return 0
        fi
        echo "  Attempt $attempt/$max_attempts - waiting..."
        sleep 5
        ((attempt++))
    done

    echo -e "${RED}Application failed to become healthy within timeout${NC}"
    return 1
}

start_stack() {
    echo -e "${YELLOW}Building and starting full Docker stack...${NC}"
    cd "$PROJECT_DIR"

    # Build the application image
    echo "Building application image..."
    docker compose --profile full build

    # Start all services
    echo "Starting services..."
    docker compose --profile full up -d

    # Wait for app to be healthy
    wait_for_app

    echo ""
    echo -e "${GREEN}========================================${NC}"
    echo -e "${GREEN}  Full Stack Started Successfully!${NC}"
    echo -e "${GREEN}========================================${NC}"
    echo ""
    echo "Access URLs:"
    echo "  - Application: http://localhost:8080"
    echo "  - Prometheus:  http://localhost:9090"
    echo "  - Grafana:     http://localhost:3000 (admin/admin)"
    echo ""
    echo "Resource Limits (App Container):"
    echo "  - CPU: 2 cores"
    echo "  - Memory: 1GB (max), 512MB (reserved)"
    echo "  - JVM Heap: 512MB"
    echo ""
    echo "Next steps:"
    echo "  1. Open Grafana at http://localhost:3000"
    echo "  2. Run load test: $0 test [smoke|load|stress|spike]"
    echo ""
}

stop_stack() {
    echo -e "${YELLOW}Stopping all containers...${NC}"
    cd "$PROJECT_DIR"
    docker compose --profile full down
    echo -e "${GREEN}All containers stopped.${NC}"
}

restart_stack() {
    stop_stack
    start_stack
}

show_logs() {
    cd "$PROJECT_DIR"
    docker compose --profile full logs -f app
}

show_status() {
    cd "$PROJECT_DIR"
    echo -e "${BLUE}Container Status:${NC}"
    docker compose --profile full ps
    echo ""
    echo -e "${BLUE}Resource Usage:${NC}"
    docker stats --no-stream show_reservation_app show_reservation_mysql 2>/dev/null || true
}

run_test() {
    local scenario="${1:-smoke}"

    # Check if app is running
    if ! curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo -e "${RED}Error: Application is not running.${NC}"
        echo "Please start the stack first: $0 start"
        exit 1
    fi

    echo -e "${GREEN}Running $scenario test...${NC}"
    "$SCRIPT_DIR/run-k6-test.sh" "$scenario"
}

# Main
print_header

case "${1:-}" in
    start)
        start_stack
        ;;
    stop)
        stop_stack
        ;;
    restart)
        restart_stack
        ;;
    logs)
        show_logs
        ;;
    status)
        show_status
        ;;
    test)
        run_test "${2:-smoke}"
        ;;
    *)
        print_usage
        exit 0
        ;;
esac
