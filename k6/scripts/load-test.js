import http from 'k6/http';
import { check, sleep } from 'k6';
import { randomString, randomIntBetween } from 'https://jslib.k6.io/k6-utils/1.2.0/index.js';
import { Counter, Trend } from 'k6/metrics';

const reservationSuccess = new Counter('reservation_success');
const reservationFailed = new Counter('reservation_failed');
const holdDuration = new Trend('seat_hold_duration');

export const options = {
    stages: [
        { duration: '30s', target: 50 },   // ramp-up
        { duration: '2m', target: 50 },    // steady state
        { duration: '30s', target: 0 },    // ramp-down
    ],
    thresholds: {
        http_req_duration: ['p(95)<1000', 'p(99)<2000'],
        http_req_failed: ['rate<0.1'],
        reservation_success: ['count>10'],
    },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const CARD_COMPANIES = ['SHINHAN', 'KB', 'WOORI', 'OTHER'];

export function setup() {
    console.log('Setting up load test...');
    return {};
}

export default function () {
    const userId = `load_user_${__VU}_${__ITER}_${randomString(4)}`;

    // Step 1: Register user
    const userPayload = JSON.stringify({
        userId: userId,
        name: `Load Test User ${__VU}`,
        birthDate: '1990-01-01',
    });

    const userRes = http.post(`${BASE_URL}/api/users`, userPayload, {
        headers: { 'Content-Type': 'application/json' },
    });

    if (userRes.status !== 200 && userRes.status !== 201) {
        console.log(`User registration failed: ${userRes.status}`);
        sleep(1);
        return;
    }

    sleep(randomIntBetween(1, 2));

    // Step 2: Get available seats
    const seatsRes = http.get(`${BASE_URL}/api/shows/1/seats`);
    check(seatsRes, {
        'get seats successful': (r) => r.status === 200,
    });

    if (seatsRes.status !== 200) {
        sleep(1);
        return;
    }

    const seats = JSON.parse(seatsRes.body);
    const availableSeats = seats.filter(s => s.status === 'AVAILABLE');

    if (availableSeats.length === 0) {
        console.log('No available seats');
        sleep(1);
        return;
    }

    // Step 3: Hold random seats (1-3 seats)
    const numSeatsToHold = Math.min(randomIntBetween(1, 3), availableSeats.length);
    const seatsToHold = availableSeats
        .sort(() => Math.random() - 0.5)
        .slice(0, numSeatsToHold)
        .map(s => s.id);

    const holdPayload = JSON.stringify({
        userId: userId,
        seatIds: seatsToHold,
    });

    const holdStart = Date.now();
    const holdRes = http.post(`${BASE_URL}/api/shows/1/seats/hold`, holdPayload, {
        headers: { 'Content-Type': 'application/json' },
    });
    holdDuration.add(Date.now() - holdStart);

    check(holdRes, {
        'hold seats successful or conflict': (r) => r.status === 200 || r.status === 409,
    });

    if (holdRes.status !== 200) {
        sleep(1);
        return;
    }

    sleep(randomIntBetween(1, 3));

    // Step 4: Create reservation
    const cardCompany = CARD_COMPANIES[randomIntBetween(0, CARD_COMPANIES.length - 1)];
    const reservationPayload = JSON.stringify({
        userId: userId,
        showId: 1,
        cardCompany: cardCompany,
    });

    const reservationRes = http.post(`${BASE_URL}/api/reservations`, reservationPayload, {
        headers: { 'Content-Type': 'application/json' },
    });

    const reservationCheck = check(reservationRes, {
        'reservation created': (r) => r.status === 200 || r.status === 201,
    });

    if (reservationCheck) {
        reservationSuccess.add(1);
    } else {
        reservationFailed.add(1);
    }

    sleep(randomIntBetween(2, 5));
}

export function teardown(data) {
    console.log('Load test completed');
}
