import http from 'k6/http';
import { check, sleep } from 'k6';
import { randomString } from 'https://jslib.k6.io/k6-utils/1.2.0/index.js';

export const options = {
    vus: 1,
    duration: '30s',
    thresholds: {
        http_req_duration: ['p(95)<500'],
        http_req_failed: ['rate<0.01'],
    },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export function setup() {
    // Create a test user
    const userId = `smoke_user_${randomString(8)}`;
    const payload = JSON.stringify({
        userId: userId,
        name: 'Smoke Test User',
        birthDate: '1990-01-01',
    });

    const res = http.post(`${BASE_URL}/api/users`, payload, {
        headers: { 'Content-Type': 'application/json' },
    });

    check(res, {
        'user created': (r) => r.status === 200 || r.status === 201,
    });

    return { userId: userId };
}

export default function (data) {
    const userId = data.userId;

    // Step 1: Get available seats
    const seatsRes = http.get(`${BASE_URL}/api/shows/1/seats`);
    check(seatsRes, {
        'get seats status is 200': (r) => r.status === 200,
    });

    sleep(1);

    // Step 2: Hold seats (if available)
    if (seatsRes.status === 200) {
        const seats = JSON.parse(seatsRes.body);
        const availableSeats = seats.filter(s => s.status === 'AVAILABLE');

        if (availableSeats.length > 0) {
            const seatToHold = availableSeats[0].id;
            const holdPayload = JSON.stringify({
                userId: userId,
                seatIds: [seatToHold],
            });

            const holdRes = http.post(`${BASE_URL}/api/shows/1/seats/hold`, holdPayload, {
                headers: { 'Content-Type': 'application/json' },
            });

            check(holdRes, {
                'hold seats status is 200 or 409': (r) => r.status === 200 || r.status === 409,
            });

            sleep(1);

            // Step 3: Create reservation (if hold was successful)
            if (holdRes.status === 200) {
                const reservationPayload = JSON.stringify({
                    userId: userId,
                    showId: 1,
                    cardCompany: 'SHINHAN',
                });

                const reservationRes = http.post(`${BASE_URL}/api/reservations`, reservationPayload, {
                    headers: { 'Content-Type': 'application/json' },
                });

                check(reservationRes, {
                    'reservation created': (r) => r.status === 200 || r.status === 201 || r.status === 409,
                });
            }
        }
    }

    sleep(2);
}
