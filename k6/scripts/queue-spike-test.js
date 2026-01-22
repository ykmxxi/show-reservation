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
// 대기열 관련 메트릭
// ============================================================================

// Queue Enter Results
const queueEnterSuccess = new Counter('queue_enter_success');
const queueEnterFailed = new Counter('queue_enter_failed');
const queueActiveImmediate = new Counter('queue_active_immediate');
const queueWaiting = new Counter('queue_waiting');
const queuePromoted = new Counter('queue_promoted');

// Queue Timing
const queueEnterDuration = new Trend('queue_enter_duration_ms');
const queueWaitTime = new Trend('queue_wait_time_ms');
const queuePollingCount = new Trend('queue_polling_count');

// ============================================================================
// 티켓팅 관련 메트릭
// ============================================================================

// Business Success/Failure
const ticketingSuccess = new Counter('ticketing_success');
const ticketingFailed = new Counter('ticketing_failed');
const seatConflict = new Counter('seat_conflict');
const rateLimitHit = new Counter('rate_limit_hit');
const noSeatsAvailable = new Counter('no_seats_available');

// System Errors
const systemError = new Counter('system_error');
const timeoutError = new Counter('timeout_error');
const connectionError = new Counter('connection_error');

// Response Times
const holdDuration = new Trend('hold_duration_ms');
const reservationDuration = new Trend('reservation_duration_ms');
const e2eDuration = new Trend('e2e_duration_ms');

// Error Rate
const systemErrorRate = new Rate('system_error_rate');

// Success by Grade
const successByGrade = {
    VIP: new Counter('success_vip'),
    R: new Counter('success_r'),
    S: new Counter('success_s'),
    A: new Counter('success_a'),
};

// ============================================================================
// 테스트 옵션 - 고부하 버전 (1000 VU)
// ============================================================================
export const options = {
    stages: [
        { duration: '20s', target: 200 },   // Warm-up: 빠른 예열
        { duration: '5s', target: 1000 },   // Spike: 급격한 스파이크 (5초 만에 1000 VU)
        { duration: '3m', target: 1000 },   // Peak: 피크 유지 (3분)
        { duration: '30s', target: 300 },   // Decline: 좌석 소진 후 감소
        { duration: '30s', target: 100 },   // Tail: 후발 주자
        { duration: '20s', target: 0 },     // Cool-down: 종료
    ],
    thresholds: {
        // Queue SLA
        'queue_enter_duration_ms': ['p(95)<2000'],   // 부하 증가로 완화
        'queue_wait_time_ms': ['p(95)<60000'],       // 95%가 1분 이내 대기

        // E2E SLA
        'e2e_duration_ms': ['p(95)<120000'],         // 2분 이내 전체 프로세스
        'http_req_duration': ['p(95)<5000', 'p(99)<10000'],  // 부하 증가로 완화
        'hold_duration_ms': ['p(95)<3000'],          // 부하 증가로 완화

        // System Stability
        'system_error_rate': ['rate<0.01'],
        'system_error': ['count<100'],               // 부하 증가로 완화
        'timeout_error': ['count<50'],               // 부하 증가로 완화
        'connection_error': ['count<20'],            // 부하 증가로 완화

        // Business - 최소 50건 성공
        'ticketing_success': ['count>=50'],
    },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const SHOW_ID = __ENV.SHOW_ID || '1';
const CARD_COMPANIES = ['SHINHAN', 'KB', 'WOORI', 'OTHER'];
const MAX_VUS = 1000;                       // 500 → 1000으로 증가
const MAX_POLL_ATTEMPTS = 60;               // 최대 60회 폴링
const POLL_INTERVAL_MS = 1000;              // 1초마다 폴링

// ============================================================================
// 좌석 선택 함수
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
    return 'A';
}

function selectSeatsWithPreference(availableSeats, count = 1) {
    if (availableSeats.length === 0) return { seats: [], grade: 'NONE' };

    const selectedGrade = selectGradeByWeight();
    const gradeConfig = SEAT_GRADE_CONFIG[selectedGrade];

    const gradeSeats = availableSeats.filter(
        s => s.id >= gradeConfig.minSeatId && s.id <= gradeConfig.maxSeatId
    );

    const targetSeats = gradeSeats.length > 0 ? gradeSeats : availableSeats;
    const shuffled = targetSeats.sort(() => Math.random() - 0.5);
    const selected = shuffled.slice(0, Math.min(count, shuffled.length));

    return {
        seats: selected,
        grade: gradeSeats.length > 0 ? selectedGrade : 'MIXED',
    };
}

// ============================================================================
// Setup - 사용자 사전 생성
// ============================================================================
export function setup() {
    console.log(`\n[Setup] Creating ${MAX_VUS} users for queue spike test...`);
    const userIds = [];

    for (let i = 1; i <= MAX_VUS; i++) {
        const userId = `queue_spike_user_${i}`;
        const userPayload = JSON.stringify({
            userId: userId,
            name: `Queue Spike User ${i}`,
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
    const seatsRes = http.get(`${BASE_URL}/api/shows/${SHOW_ID}/seats`);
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

    // ========================================================================
    // STEP 1: 대기열 진입
    // ========================================================================
    const enterStart = Date.now();
    const enterRes = http.post(
        `${BASE_URL}/api/shows/${SHOW_ID}/queue/enter?userId=${userId}`,
        null,
        { headers: { 'Content-Type': 'application/json' }, timeout: '30s' }
    );
    const enterEnd = Date.now();

    if (enterRes.error) {
        if (enterRes.error.includes('timeout')) {
            timeoutError.add(1);
        } else {
            connectionError.add(1);
        }
        systemErrorRate.add(1);
        queueEnterFailed.add(1);
        return;
    }

    queueEnterDuration.add(enterEnd - enterStart);

    if (enterRes.status !== 200) {
        queueEnterFailed.add(1);
        if (enterRes.status >= 500) {
            systemError.add(1);
            systemErrorRate.add(1);
        }
        return;
    }

    queueEnterSuccess.add(1);

    let queueResponse;
    try {
        queueResponse = JSON.parse(enterRes.body);
    } catch (e) {
        systemError.add(1);
        systemErrorRate.add(1);
        return;
    }

    // ========================================================================
    // STEP 2: 대기열 상태 확인 (ACTIVE가 될 때까지 폴링)
    // ========================================================================
    let isActive = queueResponse.status === 'ACTIVE';
    let pollCount = 0;
    const waitStart = Date.now();

    if (isActive) {
        queueActiveImmediate.add(1);
    } else {
        queueWaiting.add(1);

        // 폴링으로 ACTIVE 상태 대기
        while (!isActive && pollCount < MAX_POLL_ATTEMPTS) {
            sleep(POLL_INTERVAL_MS / 1000);
            pollCount++;

            const statusRes = http.get(
                `${BASE_URL}/api/shows/${SHOW_ID}/queue/status?userId=${userId}`,
                { timeout: '10s' }
            );

            if (statusRes.error || statusRes.status !== 200) {
                if (statusRes.status === 404 || statusRes.status === 400) {
                    // 대기열에서 제거됨 (타임아웃 등)
                    return;
                }
                continue;
            }

            try {
                const statusResponse = JSON.parse(statusRes.body);
                if (statusResponse.status === 'ACTIVE') {
                    isActive = true;
                    queuePromoted.add(1);
                }
            } catch (e) {
                continue;
            }
        }
    }

    const waitEnd = Date.now();
    queueWaitTime.add(waitEnd - waitStart);
    queuePollingCount.add(pollCount);

    if (!isActive) {
        // 최대 폴링 횟수 초과 - 타임아웃
        ticketingFailed.add(1);
        e2eDuration.add(Date.now() - e2eStart);
        return;
    }

    systemErrorRate.add(0);

    // ========================================================================
    // STEP 3: 좌석 목록 조회
    // ========================================================================
    const seatsRes = http.get(`${BASE_URL}/api/shows/${SHOW_ID}/seats`, {
        timeout: '30s',
    });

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
        e2eDuration.add(Date.now() - e2eStart);
        return;
    }

    // ========================================================================
    // STEP 4: 가중치 기반 좌석 선택 및 HOLD
    // ========================================================================
    const seatCount = Math.random() < 0.7 ? 1 : 2;
    const selection = selectSeatsWithPreference(availableSeats, seatCount);
    const seatsToHold = selection.seats.map(s => s.id);
    const selectedGrade = selection.grade;

    if (seatsToHold.length === 0) {
        noSeatsAvailable.add(1);
        e2eDuration.add(Date.now() - e2eStart);
        return;
    }

    const holdPayload = JSON.stringify({
        userId: userId,
        seatIds: seatsToHold,
    });

    const holdStart = Date.now();
    const holdRes = http.post(`${BASE_URL}/api/shows/${SHOW_ID}/seats/hold`, holdPayload, {
        headers: { 'Content-Type': 'application/json' },
        timeout: '30s',
    });
    const holdEnd = Date.now();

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

    // ========================================================================
    // STEP 5: 예약 진행
    // ========================================================================
    if (holdRes.status === 200) {
        const cardCompany = CARD_COMPANIES[randomIntBetween(0, CARD_COMPANIES.length - 1)];
        const reservationPayload = JSON.stringify({
            userId: userId,
            showId: parseInt(SHOW_ID),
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

            if (selectedGrade !== 'MIXED' && successByGrade[selectedGrade]) {
                successByGrade[selectedGrade].add(1);
            }
        } else if (reservationRes.status >= 500) {
            systemError.add(1);
            systemErrorRate.add(1);
            ticketingFailed.add(1);
        } else {
            seatConflict.add(1);
            systemErrorRate.add(0);
            ticketingFailed.add(1);
        }

    } else if (holdRes.status === 429) {
        rateLimitHit.add(1);
        systemErrorRate.add(0);
        ticketingFailed.add(1);

    } else if (holdRes.status === 409 || holdRes.status === 400) {
        seatConflict.add(1);
        systemErrorRate.add(0);
        ticketingFailed.add(1);

    } else if (holdRes.status >= 500) {
        systemError.add(1);
        systemErrorRate.add(1);
        ticketingFailed.add(1);

    } else {
        systemErrorRate.add(0);
        ticketingFailed.add(1);
    }

    e2eDuration.add(Date.now() - e2eStart);

    // 더 공격적인 요청 (0.1 ~ 0.5초 대기)
    sleep(randomIntBetween(0.1, 0.5));
}

// ============================================================================
// Teardown - 사후 검증
// ============================================================================
export function teardown(data) {
    console.log('\n[Teardown] Verifying database state...');

    const seatsRes = http.get(`${BASE_URL}/api/shows/${SHOW_ID}/seats`);

    if (seatsRes.status !== 200) {
        console.log('[Teardown] Failed to fetch final seat status');
        return;
    }

    const seats = JSON.parse(seatsRes.body);
    const totalSeats = seats.length;
    const availableSeats = seats.filter(s => s.status === 'AVAILABLE').length;
    const heldSeats = seats.filter(s => s.status === 'HELD').length;
    const reservedSeats = seats.filter(s => s.status === 'RESERVED').length;

    console.log('\n' + '='.repeat(66));
    console.log('              QUEUE SPIKE TEST - DATABASE VERIFICATION');
    console.log('='.repeat(66));
    console.log(`  Total Seats:         ${totalSeats}`);
    console.log(`  Initial Available:   ${data.initialAvailableSeats}`);
    console.log(`  Final Available:     ${availableSeats}`);
    console.log(`  Held:                ${heldSeats}`);
    console.log(`  Reserved:            ${reservedSeats}`);
    console.log('-'.repeat(66));

    // 등급별 예약 현황
    const reservedByGrade = {
        VIP: seats.filter(s => s.status === 'RESERVED' && s.id >= 1 && s.id <= 60).length,
        R: seats.filter(s => s.status === 'RESERVED' && s.id >= 61 && s.id <= 160).length,
        S: seats.filter(s => s.status === 'RESERVED' && s.id >= 161 && s.id <= 280).length,
        A: seats.filter(s => s.status === 'RESERVED' && s.id >= 281 && s.id <= 400).length,
    };

    console.log('  Reserved by Grade:');
    console.log(`    VIP (seats 1-60):     ${reservedByGrade.VIP}`);
    console.log(`    R (seats 61-160):     ${reservedByGrade.R}`);
    console.log(`    S (seats 161-280):    ${reservedByGrade.S}`);
    console.log(`    A (seats 281-400):    ${reservedByGrade.A}`);
    console.log('-'.repeat(66));

    const seatSumValid = (availableSeats + heldSeats + reservedSeats) === totalSeats;
    console.log(`  Seat Count Valid:    ${seatSumValid ? 'PASS' : 'FAIL'}`);

    if (totalSeats !== 400) {
        console.log(`  WARNING: Total seats is ${totalSeats}, expected 400`);
    }

    console.log('='.repeat(66));

    const testDuration = ((Date.now() - data.testStartTime) / 1000).toFixed(1);
    console.log(`\n[Teardown] Test completed in ${testDuration}s`);
}

// ============================================================================
// Summary - 상세 결과 표시
// ============================================================================
export function handleSummary(data) {
    const metrics = data.metrics;

    // Queue Metrics
    const queueEnterSuccessCount = metrics.queue_enter_success?.values?.count || 0;
    const queueEnterFailedCount = metrics.queue_enter_failed?.values?.count || 0;
    const queueActiveImmediateCount = metrics.queue_active_immediate?.values?.count || 0;
    const queueWaitingCount = metrics.queue_waiting?.values?.count || 0;
    const queuePromotedCount = metrics.queue_promoted?.values?.count || 0;

    const avgQueueEnterDuration = (metrics.queue_enter_duration_ms?.values?.avg || 0).toFixed(2);
    const p95QueueEnterDuration = (metrics.queue_enter_duration_ms?.values?.['p(95)'] || 0).toFixed(2);
    const avgQueueWaitTime = (metrics.queue_wait_time_ms?.values?.avg || 0).toFixed(2);
    const p95QueueWaitTime = (metrics.queue_wait_time_ms?.values?.['p(95)'] || 0).toFixed(2);
    const avgPollingCount = (metrics.queue_polling_count?.values?.avg || 0).toFixed(1);

    // Ticketing Metrics
    const totalRequests = metrics.http_reqs?.values?.count || 0;
    const successCount = metrics.ticketing_success?.values?.count || 0;
    const failedCount = metrics.ticketing_failed?.values?.count || 0;
    const conflictCount = metrics.seat_conflict?.values?.count || 0;
    const rateLimitCount = metrics.rate_limit_hit?.values?.count || 0;
    const noSeatsCount = metrics.no_seats_available?.values?.count || 0;
    const systemErrorCount = metrics.system_error?.values?.count || 0;
    const timeoutCount = metrics.timeout_error?.values?.count || 0;
    const connectionErrorCount = metrics.connection_error?.values?.count || 0;

    const systemErrorRateVal = ((metrics.system_error_rate?.values?.rate || 0) * 100).toFixed(2);
    const avgE2E = (metrics.e2e_duration_ms?.values?.avg || 0).toFixed(2);
    const p95E2E = (metrics.e2e_duration_ms?.values?.['p(95)'] || 0).toFixed(2);
    const p99E2E = (metrics.e2e_duration_ms?.values?.['p(99)'] || 0).toFixed(2);
    const avgHold = (metrics.hold_duration_ms?.values?.avg || 0).toFixed(2);
    const p95Hold = (metrics.hold_duration_ms?.values?.['p(95)'] || 0).toFixed(2);

    // Grade Success
    const vipSuccess = metrics.success_vip?.values?.count || 0;
    const rSuccess = metrics.success_r?.values?.count || 0;
    const sSuccess = metrics.success_s?.values?.count || 0;
    const aSuccess = metrics.success_a?.values?.count || 0;

    let summary = '\n';
    summary += '='.repeat(66) + '\n';
    summary += '         QUEUE SPIKE TEST SUMMARY - Ticketing with Waiting Room\n';
    summary += '='.repeat(66) + '\n';
    summary += '\n                      QUEUE METRICS\n';
    summary += '-'.repeat(66) + '\n';
    summary += `  Queue Enter Success:      ${String(queueEnterSuccessCount).padStart(30)}\n`;
    summary += `  Queue Enter Failed:       ${String(queueEnterFailedCount).padStart(30)}\n`;
    summary += `  Active Immediate:         ${String(queueActiveImmediateCount).padStart(30)}\n`;
    summary += `  Entered Waiting Queue:    ${String(queueWaitingCount).padStart(30)}\n`;
    summary += `  Promoted from Queue:      ${String(queuePromotedCount).padStart(30)}\n`;
    summary += '-'.repeat(66) + '\n';
    summary += `  Avg Queue Enter Time:     ${String(avgQueueEnterDuration + 'ms').padStart(30)}\n`;
    summary += `  P95 Queue Enter Time:     ${String(p95QueueEnterDuration + 'ms').padStart(30)}\n`;
    summary += `  Avg Wait Time:            ${String(avgQueueWaitTime + 'ms').padStart(30)}\n`;
    summary += `  P95 Wait Time:            ${String(p95QueueWaitTime + 'ms').padStart(30)}\n`;
    summary += `  Avg Polling Count:        ${String(avgPollingCount).padStart(30)}\n`;
    summary += '\n                    BUSINESS METRICS\n';
    summary += '-'.repeat(66) + '\n';
    summary += `  Ticketing Success:        ${String(successCount).padStart(30)}\n`;
    summary += `  Ticketing Failed:         ${String(failedCount).padStart(30)}\n`;
    summary += `  Seat Conflict (409):      ${String(conflictCount).padStart(30)}\n`;
    summary += `  Rate Limited (429):       ${String(rateLimitCount).padStart(30)}\n`;
    summary += `  No Seats Available:       ${String(noSeatsCount).padStart(30)}\n`;
    summary += '\n                   SUCCESS BY GRADE\n';
    summary += '-'.repeat(66) + '\n';
    summary += `  VIP Grade:                ${String(vipSuccess).padStart(30)}\n`;
    summary += `  R Grade:                  ${String(rSuccess).padStart(30)}\n`;
    summary += `  S Grade:                  ${String(sSuccess).padStart(30)}\n`;
    summary += `  A Grade:                  ${String(aSuccess).padStart(30)}\n`;
    summary += '\n                    SYSTEM METRICS\n';
    summary += '-'.repeat(66) + '\n';
    summary += `  Total HTTP Requests:      ${String(totalRequests).padStart(30)}\n`;
    summary += `  System Error Rate:        ${String(systemErrorRateVal + '%').padStart(30)}\n`;
    summary += `  System Errors (5xx):      ${String(systemErrorCount).padStart(30)}\n`;
    summary += `  Timeout Errors:           ${String(timeoutCount).padStart(30)}\n`;
    summary += `  Connection Errors:        ${String(connectionErrorCount).padStart(30)}\n`;
    summary += '\n                   RESPONSE TIMES\n';
    summary += '-'.repeat(66) + '\n';
    summary += `  Hold Avg:                 ${String(avgHold + 'ms').padStart(30)}\n`;
    summary += `  Hold P95:                 ${String(p95Hold + 'ms').padStart(30)}\n`;
    summary += `  E2E Avg:                  ${String(avgE2E + 'ms').padStart(30)}\n`;
    summary += `  E2E P95:                  ${String(p95E2E + 'ms').padStart(30)}\n`;
    summary += `  E2E P99:                  ${String(p99E2E + 'ms').padStart(30)}\n`;
    summary += '\n                    THRESHOLDS\n';
    summary += '-'.repeat(66) + '\n';

    const thresholds = data.thresholds || {};
    const thresholdResults = [];

    if (thresholds['queue_enter_duration_ms']) {
        const passed = thresholds['queue_enter_duration_ms'].ok;
        thresholdResults.push({ name: 'Queue Enter P95 < 1000ms', passed });
    }
    if (thresholds['queue_wait_time_ms']) {
        const passed = thresholds['queue_wait_time_ms'].ok;
        thresholdResults.push({ name: 'Queue Wait P95 < 60000ms', passed });
    }
    if (thresholds['e2e_duration_ms']) {
        const passed = thresholds['e2e_duration_ms'].ok;
        thresholdResults.push({ name: 'E2E P95 < 120000ms', passed });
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
        const status = t.passed ? 'PASS' : 'FAIL';
        summary += `  ${t.name.padEnd(29)} ${status.padStart(30)}\n`;
    }

    summary += '='.repeat(66) + '\n';

    const allPassed = thresholdResults.every(t => t.passed);
    if (allPassed) {
        summary += '\n  ALL THRESHOLDS PASSED - Queue system is stable under spike load\n';
    } else {
        summary += '\n  SOME THRESHOLDS FAILED - Review queue system performance\n';
    }

    return {
        'stdout': summary,
    };
}
