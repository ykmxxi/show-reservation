import http from 'k6/http';
import { check, sleep } from 'k6';
import { randomIntBetween } from 'https://jslib.k6.io/k6-utils/1.2.0/index.js';
import { Counter, Rate, Trend } from 'k6/metrics';

// ============================================================================
// 좌석 등급 설정 - 현실적인 가중치 기반 좌석 선택
// ============================================================================
const SEAT_GRADE_CONFIG = {
    VIP: { weight: 0.40, minSeatId: 1, maxSeatId: 60 },    // rows 1-3
    R:   { weight: 0.30, minSeatId: 61, maxSeatId: 160 },  // rows 4-8
    S:   { weight: 0.20, minSeatId: 161, maxSeatId: 280 }, // rows 9-14
    A:   { weight: 0.10, minSeatId: 281, maxSeatId: 400 }, // rows 15-20
};

// ============================================================================
// 메트릭 정의
// ============================================================================

// 비즈니스 성공/실패 메트릭
const ticketingSuccess = new Counter('ticketing_success');
const seatConflict = new Counter('seat_conflict');         // 409: 이미 선점된 좌석
const rateLimitHit = new Counter('rate_limit_hit');        // 429: Rate Limit
const noSeatsAvailable = new Counter('no_seats_available'); // 매진

// 시스템 에러 메트릭 (0에 가까워야 함)
const systemError = new Counter('system_error');           // 5xx 에러
const timeoutError = new Counter('timeout_error');         // 요청 타임아웃
const connectionError = new Counter('connection_error');   // 연결 실패

// 응답 시간 메트릭
const holdDuration = new Trend('hold_duration_ms');
const reservationDuration = new Trend('reservation_duration_ms');
const e2eDuration = new Trend('e2e_duration_ms');

// 에러율 추적
const systemErrorRate = new Rate('system_error_rate');

// 등급별 성공 메트릭
const successByGrade = {
    VIP: new Counter('success_vip'),
    R: new Counter('success_r'),
    S: new Counter('success_s'),
    A: new Counter('success_a'),
};

// ============================================================================
// 테스트 옵션
// ============================================================================
export const options = {
    stages: [
        { duration: '30s', target: 100 },  // Warm-up: 오픈 전 브라우징
        { duration: '10s', target: 500 },  // Spike: 티켓팅 오픈
        { duration: '2m', target: 500 },   // Peak: 피크 유지
        { duration: '30s', target: 150 },  // Decline: 좌석 소진
        { duration: '1m', target: 100 },   // Tail: 후발 주자
        { duration: '20s', target: 0 },    // Cool-down: 종료
    ],
    thresholds: {
        // SLA
        'http_req_duration': ['p(95)<3000', 'p(99)<5000'],
        'hold_duration_ms': ['p(95)<2000'],
        'e2e_duration_ms': ['p(95)<5000'],

        // 시스템 안정성
        'system_error_rate': ['rate<0.01'],  // <1%
        'system_error': ['count<50'],
        'timeout_error': ['count<20'],
        'connection_error': ['count<10'],

        // 비즈니스 - 최소 50건 성공
        'ticketing_success': ['count>=50'],
    },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const CARD_COMPANIES = ['SHINHAN', 'KB', 'WOORI', 'OTHER'];
const MAX_VUS = 500;

// ============================================================================
// 좌석 선택 함수 - 등급별 가중치 기반 랜덤 선택
// ============================================================================
function selectGradeByWeight() {
    const random = Math.random();
    let cumulative = 0;

    for (const [grade, config] of Object.entries(SEAT_GRADE_CONFIG)) {
        cumulative += config.weight;
        if (random < cumulative) {
            return grade;
        }
    }
    return 'A'; // fallback
}

function selectSeatsWithPreference(availableSeats, count = 1) {
    if (availableSeats.length === 0) return [];

    const selectedGrade = selectGradeByWeight();
    const gradeConfig = SEAT_GRADE_CONFIG[selectedGrade];

    // 선택된 등급의 가용 좌석 필터링
    const gradeSeats = availableSeats.filter(
        s => s.id >= gradeConfig.minSeatId && s.id <= gradeConfig.maxSeatId
    );

    // 해당 등급에 좌석이 없으면 전체에서 랜덤 선택
    const targetSeats = gradeSeats.length > 0 ? gradeSeats : availableSeats;

    // 랜덤하게 count개 선택
    const shuffled = targetSeats.sort(() => Math.random() - 0.5);
    const selected = shuffled.slice(0, Math.min(count, shuffled.length));

    return {
        seats: selected,
        grade: gradeSeats.length > 0 ? selectedGrade : 'MIXED',
    };
}

function getSeatGrade(seatId) {
    for (const [grade, config] of Object.entries(SEAT_GRADE_CONFIG)) {
        if (seatId >= config.minSeatId && seatId <= config.maxSeatId) {
            return grade;
        }
    }
    return 'UNKNOWN';
}

// ============================================================================
// Setup - 사용자 사전 생성
// ============================================================================
export function setup() {
    console.log(`\n[Setup] Creating ${MAX_VUS} users for spike test...`);
    const userIds = [];

    for (let i = 1; i <= MAX_VUS; i++) {
        const userId = `spike_user_${i}`;
        const userPayload = JSON.stringify({
            userId: userId,
            name: `Spike User ${i}`,
            birthDate: '1990-01-01',
        });

        const res = http.post(`${BASE_URL}/api/users`, userPayload, {
            headers: { 'Content-Type': 'application/json' },
        });

        if (res.status === 200 || res.status === 201) {
            userIds.push(userId);
        }
    }

    console.log(`[Setup] ${userIds.length} users created successfully.`);

    if (userIds.length === 0) {
        throw new Error('[Setup] Failed to create any users. Aborting test.');
    }

    // 초기 좌석 상태 확인
    const seatsRes = http.get(`${BASE_URL}/api/shows/1/seats`);
    let initialAvailableSeats = 0;
    if (seatsRes.status === 200) {
        const seats = JSON.parse(seatsRes.body);
        initialAvailableSeats = seats.filter(s => s.status === 'AVAILABLE').length;
    }

    console.log(`[Setup] Initial available seats: ${initialAvailableSeats}`);

    return {
        userIds: userIds,
        initialAvailableSeats: initialAvailableSeats,
        testStartTime: Date.now(),
    };
}

// ============================================================================
// Main Test Function
// ============================================================================
export default function (data) {
    const e2eStart = Date.now();

    // VU별로 고유 사용자 할당
    const userIndex = (__VU - 1) % data.userIds.length;
    const userId = data.userIds[userIndex];

    // 1. 좌석 목록 조회
    const seatsRes = http.get(`${BASE_URL}/api/shows/1/seats`, {
        timeout: '30s',
    });

    // 타임아웃/연결 에러 처리
    if (seatsRes.error) {
        if (seatsRes.error.includes('timeout')) {
            timeoutError.add(1);
        } else {
            connectionError.add(1);
        }
        systemErrorRate.add(1);
        return;
    }

    if (seatsRes.status !== 200) {
        if (seatsRes.status >= 500) {
            systemError.add(1);
            systemErrorRate.add(1);
        }
        return;
    }

    let seats;
    try {
        seats = JSON.parse(seatsRes.body);
    } catch (e) {
        systemError.add(1);
        systemErrorRate.add(1);
        return;
    }

    const availableSeats = seats.filter(s => s.status === 'AVAILABLE');

    if (availableSeats.length === 0) {
        noSeatsAvailable.add(1);
        return;
    }

    // 2. 가중치 기반 좌석 선택 (1-2개 랜덤)
    const seatCount = Math.random() < 0.7 ? 1 : 2; // 70%는 1개, 30%는 2개
    const selection = selectSeatsWithPreference(availableSeats, seatCount);
    const seatsToHold = selection.seats.map(s => s.id);
    const selectedGrade = selection.grade;

    if (seatsToHold.length === 0) {
        noSeatsAvailable.add(1);
        return;
    }

    // 3. 좌석 선점 (HOLD)
    const holdPayload = JSON.stringify({
        userId: userId,
        seatIds: seatsToHold,
    });

    const holdStart = Date.now();
    const holdRes = http.post(`${BASE_URL}/api/shows/1/seats/hold`, holdPayload, {
        headers: { 'Content-Type': 'application/json' },
        timeout: '30s',
    });
    const holdEnd = Date.now();

    // 타임아웃/연결 에러 처리
    if (holdRes.error) {
        if (holdRes.error.includes('timeout')) {
            timeoutError.add(1);
        } else {
            connectionError.add(1);
        }
        systemErrorRate.add(1);
        return;
    }

    holdDuration.add(holdEnd - holdStart);

    // 4. Hold 결과 처리
    if (holdRes.status === 200) {
        // Hold 성공 -> 예약 진행
        const cardCompany = CARD_COMPANIES[randomIntBetween(0, CARD_COMPANIES.length - 1)];
        const reservationPayload = JSON.stringify({
            userId: userId,
            showId: 1,
            cardCompany: cardCompany,
        });

        const reservationStart = Date.now();
        const reservationRes = http.post(`${BASE_URL}/api/reservations`, reservationPayload, {
            headers: { 'Content-Type': 'application/json' },
            timeout: '30s',
        });
        const reservationEnd = Date.now();

        reservationDuration.add(reservationEnd - reservationStart);

        if (reservationRes.error) {
            if (reservationRes.error.includes('timeout')) {
                timeoutError.add(1);
            } else {
                connectionError.add(1);
            }
            systemErrorRate.add(1);
            return;
        }

        const success = check(reservationRes, {
            'reservation successful': (r) => r.status === 200 || r.status === 201,
        });

        if (success) {
            ticketingSuccess.add(1);
            systemErrorRate.add(0);

            // 등급별 성공 카운트
            if (selectedGrade !== 'MIXED' && successByGrade[selectedGrade]) {
                successByGrade[selectedGrade].add(1);
            }
        } else if (reservationRes.status >= 500) {
            systemError.add(1);
            systemErrorRate.add(1);
        } else {
            // 4xx 에러는 비즈니스 실패
            seatConflict.add(1);
            systemErrorRate.add(0);
        }

    } else if (holdRes.status === 429) {
        rateLimitHit.add(1);
        systemErrorRate.add(0);

    } else if (holdRes.status === 409 || holdRes.status === 400) {
        seatConflict.add(1);
        systemErrorRate.add(0);

    } else if (holdRes.status >= 500) {
        systemError.add(1);
        systemErrorRate.add(1);

    } else {
        systemErrorRate.add(0);
    }

    e2eDuration.add(Date.now() - e2eStart);

    // Rate limit 고려하여 약간의 대기
    sleep(randomIntBetween(0.5, 2));
}

// ============================================================================
// Teardown - 사후 검증
// ============================================================================
export function teardown(data) {
    console.log('\n[Teardown] Verifying database state...');

    // 최종 좌석 상태 확인
    const seatsRes = http.get(`${BASE_URL}/api/shows/1/seats`);

    if (seatsRes.status !== 200) {
        console.log('[Teardown] Failed to fetch final seat status');
        return;
    }

    const seats = JSON.parse(seatsRes.body);
    const totalSeats = seats.length;
    const availableSeats = seats.filter(s => s.status === 'AVAILABLE').length;
    const heldSeats = seats.filter(s => s.status === 'HELD').length;
    const reservedSeats = seats.filter(s => s.status === 'RESERVED').length;

    console.log('\n╔══════════════════════════════════════════════════════════════╗');
    console.log('║               DATABASE STATE VERIFICATION                    ║');
    console.log('╠══════════════════════════════════════════════════════════════╣');
    console.log(`║ Total Seats:                ${String(totalSeats).padStart(30)} ║`);
    console.log(`║ Initial Available:          ${String(data.initialAvailableSeats).padStart(30)} ║`);
    console.log(`║ Final Available:            ${String(availableSeats).padStart(30)} ║`);
    console.log(`║ Held:                       ${String(heldSeats).padStart(30)} ║`);
    console.log(`║ Reserved:                   ${String(reservedSeats).padStart(30)} ║`);
    console.log('╠══════════════════════════════════════════════════════════════╣');

    // 등급별 예약 현황
    const reservedByGrade = {
        VIP: seats.filter(s => s.status === 'RESERVED' && s.id >= 1 && s.id <= 60).length,
        R: seats.filter(s => s.status === 'RESERVED' && s.id >= 61 && s.id <= 160).length,
        S: seats.filter(s => s.status === 'RESERVED' && s.id >= 161 && s.id <= 280).length,
        A: seats.filter(s => s.status === 'RESERVED' && s.id >= 281 && s.id <= 400).length,
    };

    console.log('║ Reserved by Grade:                                           ║');
    console.log(`║   VIP (seats 1-60):         ${String(reservedByGrade.VIP).padStart(30)} ║`);
    console.log(`║   R (seats 61-160):         ${String(reservedByGrade.R).padStart(30)} ║`);
    console.log(`║   S (seats 161-280):        ${String(reservedByGrade.S).padStart(30)} ║`);
    console.log(`║   A (seats 281-400):        ${String(reservedByGrade.A).padStart(30)} ║`);
    console.log('╠══════════════════════════════════════════════════════════════╣');

    // 무결성 검증
    const seatSumValid = (availableSeats + heldSeats + reservedSeats) === totalSeats;
    console.log(`║ Seat Count Valid:           ${String(seatSumValid ? '✓ PASS' : '✗ FAIL').padStart(30)} ║`);

    if (totalSeats !== 400) {
        console.log(`║ ⚠ WARNING: Total seats is ${totalSeats}, expected 400          ║`);
    }

    console.log('╚══════════════════════════════════════════════════════════════╝');

    // 중복 예약 검증 SQL 안내
    console.log('\n[Teardown] To check for duplicate reservations, run:');
    console.log('  SELECT seat_id, COUNT(*) as cnt');
    console.log('  FROM reservation_seat');
    console.log('  GROUP BY seat_id');
    console.log('  HAVING cnt > 1;');

    const testDuration = ((Date.now() - data.testStartTime) / 1000).toFixed(1);
    console.log(`\n[Teardown] Test completed in ${testDuration}s`);
}

// ============================================================================
// Summary - 상세 결과 표시
// ============================================================================
export function handleSummary(data) {
    const metrics = data.metrics;

    const totalRequests = metrics.http_reqs?.values?.count || 0;
    const successCount = metrics.ticketing_success?.values?.count || 0;
    const conflictCount = metrics.seat_conflict?.values?.count || 0;
    const rateLimitCount = metrics.rate_limit_hit?.values?.count || 0;
    const noSeatsCount = metrics.no_seats_available?.values?.count || 0;
    const systemErrorCount = metrics.system_error?.values?.count || 0;
    const timeoutCount = metrics.timeout_error?.values?.count || 0;
    const connectionErrorCount = metrics.connection_error?.values?.count || 0;

    const systemErrorRate = ((metrics.system_error_rate?.values?.rate || 0) * 100).toFixed(2);
    const avgE2E = (metrics.e2e_duration_ms?.values?.avg || 0).toFixed(2);
    const p95E2E = (metrics.e2e_duration_ms?.values?.['p(95)'] || 0).toFixed(2);
    const p99E2E = (metrics.e2e_duration_ms?.values?.['p(99)'] || 0).toFixed(2);
    const avgHold = (metrics.hold_duration_ms?.values?.avg || 0).toFixed(2);
    const p95Hold = (metrics.hold_duration_ms?.values?.['p(95)'] || 0).toFixed(2);

    // 등급별 성공
    const vipSuccess = metrics.success_vip?.values?.count || 0;
    const rSuccess = metrics.success_r?.values?.count || 0;
    const sSuccess = metrics.success_s?.values?.count || 0;
    const aSuccess = metrics.success_a?.values?.count || 0;

    let summary = '\n';
    summary += '╔══════════════════════════════════════════════════════════════╗\n';
    summary += '║            SPIKE TEST SUMMARY - Ticketing Simulation         ║\n';
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += '║                      BUSINESS METRICS                        ║\n';
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += `║ Ticketing Success:          ${String(successCount).padStart(30)} ║\n`;
    summary += `║ Seat Conflict (409):        ${String(conflictCount).padStart(30)} ║\n`;
    summary += `║ Rate Limited (429):         ${String(rateLimitCount).padStart(30)} ║\n`;
    summary += `║ No Seats Available:         ${String(noSeatsCount).padStart(30)} ║\n`;
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += '║                   SUCCESS BY GRADE                           ║\n';
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += `║ VIP Grade:                  ${String(vipSuccess).padStart(30)} ║\n`;
    summary += `║ R Grade:                    ${String(rSuccess).padStart(30)} ║\n`;
    summary += `║ S Grade:                    ${String(sSuccess).padStart(30)} ║\n`;
    summary += `║ A Grade:                    ${String(aSuccess).padStart(30)} ║\n`;
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += '║                    SYSTEM METRICS                            ║\n';
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += `║ Total HTTP Requests:        ${String(totalRequests).padStart(30)} ║\n`;
    summary += `║ System Error Rate:          ${String(systemErrorRate + '%').padStart(30)} ║\n`;
    summary += `║ System Errors (5xx):        ${String(systemErrorCount).padStart(30)} ║\n`;
    summary += `║ Timeout Errors:             ${String(timeoutCount).padStart(30)} ║\n`;
    summary += `║ Connection Errors:          ${String(connectionErrorCount).padStart(30)} ║\n`;
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += '║                   RESPONSE TIMES                             ║\n';
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += `║ Hold Avg:                   ${String(avgHold + 'ms').padStart(30)} ║\n`;
    summary += `║ Hold P95:                   ${String(p95Hold + 'ms').padStart(30)} ║\n`;
    summary += `║ E2E Avg:                    ${String(avgE2E + 'ms').padStart(30)} ║\n`;
    summary += `║ E2E P95:                    ${String(p95E2E + 'ms').padStart(30)} ║\n`;
    summary += `║ E2E P99:                    ${String(p99E2E + 'ms').padStart(30)} ║\n`;
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += '║                    THRESHOLDS                                ║\n';
    summary += '╠══════════════════════════════════════════════════════════════╣\n';

    // Threshold 결과
    const thresholds = data.thresholds || {};
    const thresholdResults = [];

    if (thresholds['e2e_duration_ms']) {
        const passed = thresholds['e2e_duration_ms'].ok;
        thresholdResults.push({ name: 'E2E P95 < 5000ms', passed });
    }
    if (thresholds['hold_duration_ms']) {
        const passed = thresholds['hold_duration_ms'].ok;
        thresholdResults.push({ name: 'Hold P95 < 2000ms', passed });
    }
    if (thresholds['system_error_rate']) {
        const passed = thresholds['system_error_rate'].ok;
        thresholdResults.push({ name: 'System Error Rate < 1%', passed });
    }
    if (thresholds['system_error']) {
        const passed = thresholds['system_error'].ok;
        thresholdResults.push({ name: 'System Errors < 50', passed });
    }
    if (thresholds['ticketing_success']) {
        const passed = thresholds['ticketing_success'].ok;
        thresholdResults.push({ name: 'Min 50 Successes', passed });
    }

    for (const t of thresholdResults) {
        const status = t.passed ? '✓ PASS' : '✗ FAIL';
        summary += `║ ${t.name.padEnd(27)} ${status.padStart(30)} ║\n`;
    }

    summary += '╚══════════════════════════════════════════════════════════════╝\n';

    // 최종 판정
    const allPassed = thresholdResults.every(t => t.passed);
    if (allPassed) {
        summary += '\n✅ ALL THRESHOLDS PASSED - System is stable under spike load\n';
    } else {
        summary += '\n❌ SOME THRESHOLDS FAILED - Review system performance\n';
    }

    return {
        'stdout': summary,
    };
}
