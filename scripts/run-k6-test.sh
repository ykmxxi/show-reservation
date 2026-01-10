#!/bin/bash

# Show Reservation - k6 Load Test Runner
# Usage: ./run-k6-test.sh [scenario] [options]
# Scenarios: smoke, load, stress, spike, concurrency, deadlock

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
K6_SCRIPTS_DIR="$PROJECT_DIR/k6/scripts"

# Default values
SCENARIO="${1:-smoke}"
BASE_URL="${BASE_URL:-http://localhost:8080}"
TARGET_SEAT_ID=""
SEAT_RANGE=""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_header() {
    echo -e "${BLUE}"
    echo "╔══════════════════════════════════════════════════════════════╗"
    echo "║           Show Reservation - k6 Load Test Runner             ║"
    echo "╚══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

print_usage() {
    echo "Usage: $0 [scenario] [options]"
    echo ""
    echo "Scenarios:"
    echo "  smoke       - Basic smoke test (1 VU, 30s)"
    echo "  load        - Load test (50 VUs, 3m with ramp)"
    echo "  stress      - Stress test (100-300 VUs, ~10m)"
    echo "  spike       - Spike test (500 VUs sudden spike)"
    echo "  concurrency - 동시성 검증 (50 VUs, 동일 좌석 경쟁)"
    echo "  deadlock    - 데드락 검증 (20 VUs, 겹치는 좌석 요청)"
    echo ""
    echo "Options:"
    echo "  --url <base_url>      Set base URL (default: http://localhost:8080)"
    echo "  --seat-id <id>        Target seat ID for concurrency test (default: 1)"
    echo "  --seat-range <s-e>    Seat range for deadlock test (default: 1-10)"
    echo "  --help                Show this help message"
    echo ""
    echo "Examples:"
    echo "  $0 smoke"
    echo "  $0 load --url http://localhost:8080"
    echo "  $0 concurrency --seat-id 5"
    echo "  $0 deadlock --seat-range 1-20"
}

check_k6() {
    if ! command -v k6 &> /dev/null; then
        echo -e "${RED}Error: k6 is not installed.${NC}"
        echo ""
        echo "Install k6 using:"
        echo "  macOS: brew install k6"
        echo "  Linux: snap install k6"
        echo "  Docker: docker run --rm -i grafana/k6 run - < script.js"
        exit 1
    fi
}

check_app() {
    echo -e "${YELLOW}Checking if application is running at $BASE_URL...${NC}"
    if curl -s --connect-timeout 5 "$BASE_URL/actuator/health" > /dev/null 2>&1; then
        echo -e "${GREEN}Application is running.${NC}"
    else
        echo -e "${RED}Warning: Application might not be running at $BASE_URL${NC}"
        echo "Make sure your Spring Boot application is started."
        read -p "Continue anyway? (y/N): " -n 1 -r
        echo
        if [[ ! $REPLY =~ ^[Yy]$ ]]; then
            exit 1
        fi
    fi
}

run_test() {
    local script_name="$1"
    local script_path="$K6_SCRIPTS_DIR/${script_name}.js"

    if [ ! -f "$script_path" ]; then
        echo -e "${RED}Error: Script not found: $script_path${NC}"
        exit 1
    fi

    echo -e "${GREEN}Running $script_name test...${NC}"
    echo "Script: $script_path"
    echo "Base URL: $BASE_URL"
    echo ""

    k6 run --env BASE_URL="$BASE_URL" "$script_path"
}

# Parse arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        --url)
            BASE_URL="$2"
            shift 2
            ;;
        --seat-id)
            TARGET_SEAT_ID="$2"
            shift 2
            ;;
        --seat-range)
            SEAT_RANGE="$2"
            shift 2
            ;;
        --help|-h)
            print_usage
            exit 0
            ;;
        smoke|load|stress|spike|concurrency|deadlock)
            SCENARIO="$1"
            shift
            ;;
        *)
            echo -e "${RED}Unknown option: $1${NC}"
            print_usage
            exit 1
            ;;
    esac
done

# Main execution
print_header
check_k6

echo -e "${YELLOW}Selected scenario: ${GREEN}$SCENARIO${NC}"
echo ""

check_app
echo ""

case $SCENARIO in
    smoke)
        run_test "smoke-test"
        ;;
    load)
        run_test "load-test"
        ;;
    stress)
        run_test "stress-test"
        ;;
    spike)
        run_test "spike-test"
        ;;
    concurrency)
        echo -e "${YELLOW}=== 동시성 검증 테스트 ===${NC}"
        echo "목적: 동일 좌석에 50명 동시 요청 시 1명만 성공하는지 검증"
        echo ""
        SEAT_ID=${TARGET_SEAT_ID:-1}
        k6 run --env BASE_URL="$BASE_URL" --env TARGET_SEAT_ID="$SEAT_ID" "$K6_SCRIPTS_DIR/concurrency-test.js"
        ;;
    deadlock)
        echo -e "${YELLOW}=== 데드락 검증 테스트 ===${NC}"
        echo "목적: 겹치는 좌석 요청 시 데드락 없이 처리되는지 검증"
        echo ""
        if [ -n "$SEAT_RANGE" ]; then
            SEAT_START=$(echo $SEAT_RANGE | cut -d'-' -f1)
            SEAT_END=$(echo $SEAT_RANGE | cut -d'-' -f2)
        else
            SEAT_START=1
            SEAT_END=10
        fi
        k6 run --env BASE_URL="$BASE_URL" --env SEAT_START="$SEAT_START" --env SEAT_END="$SEAT_END" "$K6_SCRIPTS_DIR/deadlock-test.js"
        ;;
    *)
        echo -e "${RED}Unknown scenario: $SCENARIO${NC}"
        print_usage
        exit 1
        ;;
esac

echo ""
echo -e "${GREEN}Test completed!${NC}"
echo ""
echo "View results in Grafana: http://localhost:3000"
