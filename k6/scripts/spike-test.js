import http from 'k6/http';
import { check, sleep } from 'k6';
import { randomString, randomIntBetween } from 'https://jslib.k6.io/k6-utils/1.2.0/index.js';
import { Counter, Rate, Trend } from 'k6/metrics';

const ticketingSuccess = new Counter('ticketing_success');
const ticketingFailed = new Counter('ticketing_failed');
const responseTime = new Trend('response_time_trend');
const errorRate = new Rate('error_rate');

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
        http_req_failed: ['rate<0.5'],
    },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const CARD_COMPANIES = ['SHINHAN', 'KB', 'WOORI', 'OTHER'];

export default function () {
    const startTime = Date.now();
    const userId = `spike_${__VU}_${__ITER}_${randomString(4)}`;

    // Aggressive ticketing simulation - minimal delays

    // 1. Quick user registration
    const userPayload = JSON.stringify({
        userId: userId,
        name: `Spike User ${__VU}`,
        birthDate: '1990-01-01',
    });

    const userRes = http.post(`${BASE_URL}/api/users`, userPayload, {
        headers: { 'Content-Type': 'application/json' },
        timeout: '30s',
    });

    if (userRes.status !== 200 && userRes.status !== 201) {
        errorRate.add(1);
        ticketingFailed.add(1);
        return;
    }

    // 2. Immediately get seats
    const seatsRes = http.get(`${BASE_URL}/api/shows/1/seats`, {
        timeout: '30s',
    });

    if (seatsRes.status !== 200) {
        errorRate.add(1);
        ticketingFailed.add(1);
        return;
    }

    let seats;
    try {
        seats = JSON.parse(seatsRes.body);
    } catch (e) {
        errorRate.add(1);
        ticketingFailed.add(1);
        return;
    }

    const availableSeats = seats.filter(s => s.status === 'AVAILABLE');

    if (availableSeats.length === 0) {
        ticketingFailed.add(1);
        return;
    }

    // 3. Immediately hold seats (race condition simulation)
    const numSeats = Math.min(randomIntBetween(1, 4), availableSeats.length);
    const seatsToHold = availableSeats
        .slice(0, numSeats)
        .map(s => s.id);

    const holdPayload = JSON.stringify({
        userId: userId,
        seatIds: seatsToHold,
    });

    const holdRes = http.post(`${BASE_URL}/api/shows/1/seats/hold`, holdPayload, {
        headers: { 'Content-Type': 'application/json' },
        timeout: '30s',
    });

    if (holdRes.status !== 200) {
        // Expected in spike - seats may be taken
        ticketingFailed.add(1);
        return;
    }

    // 4. Immediately create reservation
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

    const totalTime = Date.now() - startTime;
    responseTime.add(totalTime);

    const success = check(reservationRes, {
        'ticketing successful': (r) => r.status === 200 || r.status === 201,
    });

    if (success) {
        ticketingSuccess.add(1);
        console.log(`VU ${__VU}: Ticketing SUCCESS in ${totalTime}ms`);
    } else {
        ticketingFailed.add(1);
        errorRate.add(1);
    }

    // Minimal sleep to simulate real user behavior
    sleep(randomIntBetween(0.1, 0.5));
}

export function handleSummary(data) {
    const metrics = data.metrics;

    let summary = '\n';
    summary += '╔══════════════════════════════════════════════════════════════╗\n';
    summary += '║              SPIKE TEST SUMMARY (Ticketing Open)             ║\n';
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += `║ Total HTTP Requests:        ${String(metrics.http_reqs?.values?.count || 0).padStart(30)} ║\n`;
    summary += `║ Failed Requests Rate:       ${String(((metrics.http_req_failed?.values?.rate || 0) * 100).toFixed(2) + '%').padStart(30)} ║\n`;
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += `║ Ticketing Success:          ${String(metrics.ticketing_success?.values?.count || 0).padStart(30)} ║\n`;
    summary += `║ Ticketing Failed:           ${String(metrics.ticketing_failed?.values?.count || 0).padStart(30)} ║\n`;
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += `║ Avg Response Time:          ${String((metrics.http_req_duration?.values?.avg || 0).toFixed(2) + 'ms').padStart(30)} ║\n`;
    summary += `║ P50 Response Time:          ${String((metrics.http_req_duration?.values['p(50)'] || 0).toFixed(2) + 'ms').padStart(30)} ║\n`;
    summary += `║ P95 Response Time:          ${String((metrics.http_req_duration?.values['p(95)'] || 0).toFixed(2) + 'ms').padStart(30)} ║\n`;
    summary += `║ P99 Response Time:          ${String((metrics.http_req_duration?.values['p(99)'] || 0).toFixed(2) + 'ms').padStart(30)} ║\n`;
    summary += `║ Max Response Time:          ${String((metrics.http_req_duration?.values?.max || 0).toFixed(2) + 'ms').padStart(30)} ║\n`;
    summary += '╚══════════════════════════════════════════════════════════════╝\n';

    return {
        'stdout': summary,
    };
}
