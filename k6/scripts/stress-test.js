import http from 'k6/http';
import { check, sleep } from 'k6';
import { randomString, randomIntBetween } from 'https://jslib.k6.io/k6-utils/1.2.0/index.js';
import { Counter, Rate } from 'k6/metrics';

const successRate = new Rate('success_rate');
const errorRate = new Rate('error_rate');
const reservationAttempts = new Counter('reservation_attempts');

export const options = {
    stages: [
        { duration: '1m', target: 100 },   // ramp to 100 users
        { duration: '2m', target: 100 },   // stay at 100
        { duration: '1m', target: 200 },   // ramp to 200 users
        { duration: '2m', target: 200 },   // stay at 200
        { duration: '1m', target: 300 },   // ramp to 300 users
        { duration: '2m', target: 300 },   // stay at 300
        { duration: '1m', target: 0 },     // ramp down
    ],
    thresholds: {
        http_req_duration: ['p(95)<3000'],
        http_req_failed: ['rate<0.3'],
        success_rate: ['rate>0.5'],
    },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const CARD_COMPANIES = ['SHINHAN', 'KB', 'WOORI', 'OTHER'];

export default function () {
    const userId = `stress_${__VU}_${__ITER}_${randomString(4)}`;

    // Register user
    const userPayload = JSON.stringify({
        userId: userId,
        name: `Stress User ${__VU}`,
        birthDate: '1990-01-01',
    });

    const userRes = http.post(`${BASE_URL}/api/users`, userPayload, {
        headers: { 'Content-Type': 'application/json' },
        timeout: '10s',
    });

    if (userRes.status !== 200 && userRes.status !== 201) {
        errorRate.add(1);
        sleep(0.5);
        return;
    }

    // Get seats
    const seatsRes = http.get(`${BASE_URL}/api/shows/1/seats`, {
        timeout: '10s',
    });

    if (seatsRes.status !== 200) {
        errorRate.add(1);
        sleep(0.5);
        return;
    }

    const seats = JSON.parse(seatsRes.body);
    const availableSeats = seats.filter(s => s.status === 'AVAILABLE');

    if (availableSeats.length === 0) {
        sleep(0.5);
        return;
    }

    // Hold seats
    const numSeats = Math.min(randomIntBetween(1, 5), availableSeats.length);
    const seatsToHold = availableSeats
        .sort(() => Math.random() - 0.5)
        .slice(0, numSeats)
        .map(s => s.id);

    const holdPayload = JSON.stringify({
        userId: userId,
        seatIds: seatsToHold,
    });

    const holdRes = http.post(`${BASE_URL}/api/shows/1/seats/hold`, holdPayload, {
        headers: { 'Content-Type': 'application/json' },
        timeout: '10s',
    });

    if (holdRes.status !== 200) {
        errorRate.add(1);
        sleep(0.3);
        return;
    }

    sleep(randomIntBetween(1, 2));

    // Create reservation
    reservationAttempts.add(1);
    const cardCompany = CARD_COMPANIES[randomIntBetween(0, CARD_COMPANIES.length - 1)];
    const reservationPayload = JSON.stringify({
        userId: userId,
        showId: 1,
        cardCompany: cardCompany,
    });

    const reservationRes = http.post(`${BASE_URL}/api/reservations`, reservationPayload, {
        headers: { 'Content-Type': 'application/json' },
        timeout: '15s',
    });

    const success = check(reservationRes, {
        'reservation successful': (r) => r.status === 200 || r.status === 201,
    });

    if (success) {
        successRate.add(1);
    } else {
        errorRate.add(1);
    }

    sleep(randomIntBetween(1, 3));
}

export function handleSummary(data) {
    return {
        'stdout': textSummary(data, { indent: ' ', enableColors: true }),
    };
}

function textSummary(data, options) {
    const metrics = data.metrics;
    let summary = '\n========== STRESS TEST SUMMARY ==========\n';
    summary += `Total Requests: ${metrics.http_reqs?.values?.count || 0}\n`;
    summary += `Failed Requests: ${metrics.http_req_failed?.values?.passes || 0}\n`;
    summary += `Avg Response Time: ${(metrics.http_req_duration?.values?.avg || 0).toFixed(2)}ms\n`;
    summary += `P95 Response Time: ${(metrics.http_req_duration?.values['p(95)'] || 0).toFixed(2)}ms\n`;
    summary += `P99 Response Time: ${(metrics.http_req_duration?.values['p(99)'] || 0).toFixed(2)}ms\n`;
    summary += `Reservation Attempts: ${metrics.reservation_attempts?.values?.count || 0}\n`;
    summary += `Success Rate: ${((metrics.success_rate?.values?.rate || 0) * 100).toFixed(2)}%\n`;
    summary += '==========================================\n';
    return summary;
}
