import http from 'k6/http';
import { check, sleep } from 'k6';
import { randomIntBetween } from 'https://jslib.k6.io/k6-utils/1.2.0/index.js';
import { Counter, Rate, Trend } from 'k6/metrics';

// 1. Refined metrics to distinguish business conflicts from system errors
const ticketingSuccess = new Counter('ticketing_success');
const ticketingConflict = new Counter('ticketing_conflict'); // Expected failure (e.g., 409 seat already taken)
const rateLimitHit = new Counter('rate_limit_hit'); // Expected when rate limit exceeded (429)
const systemError = new Counter('system_error'); // Unexpected failure (e.g., 500, timeout)
const responseTime = new Trend('response_time_trend');
const errorRate = new Rate('error_rate'); // Tracks system errors for threshold

export const options = {
    stages: [
        { duration: '10s', target: 10 },   // warm up
        { duration: '5s', target: 500 },   // SPIKE! (ticketing open simulation)
        { duration: '1m', target: 500 },   // maintain spike
        { duration: '10s', target: 50 },   // quick recovery
        { duration: '1m', target: 50 },    // steady state
        { duration: '10s', target: 0 },    // ramp down
    ],
    thresholds: {
        http_req_duration: ['p(95)<5000'],
        // Threshold should focus on system errors, not business conflicts
        system_error: ['count<100'],
        error_rate: ['rate<0.1']
    },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const CARD_COMPANIES = ['SHINHAN', 'KB', 'WOORI', 'OTHER'];
const MAX_VUS = options.stages[2].target;

// 2. Pre-create users in the setup phase to isolate the test target
export function setup() {
    console.log(`Setting up spike test by pre-creating ${MAX_VUS} users...`);
    const userIds = [];
    // Create one user for each potential VU
    for (let i = 1; i <= MAX_VUS; i++) {
        const userId = `spike_user_${i}`;
        const userPayload = JSON.stringify({
            userId: userId,
            name: `Spike Pre-Setup User ${i}`,
            birthDate: '1990-01-01',
        });
        // In a real scenario, you might do this in parallel, but for setup, sequential is fine.
        const res = http.post(`${BASE_URL}/api/users`, userPayload, {
            headers: { 'Content-Type': 'application/json' },
        });
        if (res.status === 200 || res.status === 201) {
            userIds.push(userId);
        }
    }
    console.log(`${userIds.length} users created for the test.`);
    if (userIds.length === 0) {
        throw new Error('No users could be created in setup phase. Aborting test.');
    }
    return { userIds: userIds };
}


export default function (data) {
    const startTime = Date.now();

    // Use a pre-created user from the setup phase
    const userIndex = (__VU - 1) % data.userIds.length;
    const userId = data.userIds[userIndex];

    // Get available seats
    const seatsRes = http.get(`${BASE_URL}/api/shows/1/seats`, {
        timeout: '30s',
    });

    if (seatsRes.status !== 200) {
        systemError.add(1);
        errorRate.add(1);
        return;
    }

    let seats;
    try {
        seats = JSON.parse(seatsRes.body);
    } catch (e) {
        systemError.add(1);
        errorRate.add(1);
        return;
    }

    const availableSeats = seats.filter(s => s.status === 'AVAILABLE');

    if (availableSeats.length === 0) {
        // No seats available is a valid business outcome during a spike
        return;
    }

    // 3. Create high contention: all VUs compete for the first available seat
    const seatsToHold = availableSeats.slice(0, 1).map(s => s.id);

    const holdPayload = JSON.stringify({
        userId: userId,
        seatIds: seatsToHold,
    });

    const holdRes = http.post(`${BASE_URL}/api/shows/1/seats/hold`, holdPayload, {
        headers: { 'Content-Type': 'application/json' },
        timeout: '30s',
    });

    // Classify outcome and attempt reservation if hold is successful
    if (holdRes.status === 200) {
        // HOLD SUCCESSFUL -> ATTEMPT RESERVATION
        const cardCompany = CARD_COMPANIES[randomIntBetween(0, CARD_COMPANIES.length - 1)];
        const reservationPayload = JSON.stringify({
            userId: userId,
            showId: 1,
            cardCompany: cardCompany,
        });

        const reservationRes = http.post(`${BASE_URL}/api/reservations`, reservationPayload, {
            headers: { 'Content-Type': 'application/json' },
            timeout: '30s',
        });
        
        const success = check(reservationRes, {
            'reservation successful': (r) => r.status === 200 || r.status === 201,
        });

        if (success) {
            ticketingSuccess.add(1);
        } else {
            // This is unexpected: Hold worked but reservation failed. Treat as system error.
            systemError.add(1);
            errorRate.add(1);
        }

    } else if (holdRes.status === 429) {
        // RATE LIMITED -> Expected when exceeding 5 requests per 10 seconds
        rateLimitHit.add(1);
        // Note: Rate limit is expected behavior, not added to error_rate
    } else if (holdRes.status === 409 || holdRes.status === 400) {
        // HOLD CONFLICT -> This is an expected business outcome in a race.
        ticketingConflict.add(1);
    } else {
        // HOLD FAILED with 5xx or TIMEOUT -> This is a true system error.
        systemError.add(1);
        errorRate.add(1);
    }
    
    responseTime.add(Date.now() - startTime);
    sleep(randomIntBetween(0.1, 0.5));
}

export function handleSummary(data) {
    const metrics = data.metrics;

    let summary = '\n';
    summary += '╔══════════════════════════════════════════════════════════════╗\n';
    summary += '║          REFINED SPIKE TEST SUMMARY (Lock Contention)        ║\n';
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += `║ Total HTTP Requests:        ${String(metrics.http_reqs?.values?.count || 0).padStart(30)} ║\n`;
    summary += `║ System Error Rate (5xx+):   ${String(((metrics.error_rate?.values?.rate || 0) * 100).toFixed(2) + '%').padStart(30)} ║\n`;
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += `║ Ticketing Success (2xx):    ${String(metrics.ticketing_success?.values?.count || 0).padStart(30)} ║\n`;
    summary += `║ Ticketing Conflict (4xx):   ${String(metrics.ticketing_conflict?.values?.count || 0).padStart(30)} ║\n`;
    summary += `║ Rate Limit Hit (429):       ${String(metrics.rate_limit_hit?.values?.count || 0).padStart(30)} ║\n`;
    summary += `║ System Errors (Server/DB):  ${String(metrics.system_error?.values?.count || 0).padStart(30)} ║\n`;
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += `║ Avg Response Time:          ${String((metrics.response_time_trend?.values?.avg || 0).toFixed(2) + 'ms').padStart(30)} ║\n`;
    summary += `║ P95 Response Time:          ${String((metrics.response_time_trend?.values['p(95)'] || 0).toFixed(2) + 'ms').padStart(30)} ║\n`;
    summary += '╚══════════════════════════════════════════════════════════════╝\n';

    return {
        'stdout': summary,
    };
}
