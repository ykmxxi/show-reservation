import http from 'k6/http';
import { sleep } from 'k6';
import { Counter } from 'k6/metrics';

// Metrics for Rate Limiting validation
const rateLimitTriggered = new Counter('rate_limit_triggered'); // 429 responses after limit exceeded
const rateLimitFalsePositive = new Counter('rate_limit_false_positive'); // 429 responses within limit (should be 0)
const successWithinLimit = new Counter('success_within_limit'); // 200/409 within first 5 requests
const rateLimitReset = new Counter('rate_limit_reset'); // Successful request after 10s wait

export const options = {
    scenarios: {
        rate_limit_validation: {
            executor: 'per-vu-iterations',
            vus: 10,
            iterations: 1,
            maxDuration: '60s',
        },
    },
    thresholds: {
        // Rate limit must be triggered (each VU should hit it)
        'rate_limit_triggered': ['count>=10'],
        // No false positives (429 within first 5 requests)
        'rate_limit_false_positive': ['count==0'],
    },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export function setup() {
    console.log('Setting up Rate Limit validation test...');
    const userIds = [];

    // Create one user per VU
    for (let i = 1; i <= options.scenarios.rate_limit_validation.vus; i++) {
        const userId = `ratelimit_user_${i}_${Date.now()}`;
        const userPayload = JSON.stringify({
            userId: userId,
            name: `Rate Limit Test User ${i}`,
            birthDate: '1990-01-01',
        });

        const res = http.post(`${BASE_URL}/api/users`, userPayload, {
            headers: { 'Content-Type': 'application/json' },
        });

        if (res.status === 200 || res.status === 201) {
            userIds.push(userId);
        }
    }

    console.log(`${userIds.length} users created for rate limit testing.`);

    if (userIds.length === 0) {
        throw new Error('No users could be created in setup phase. Aborting test.');
    }

    return { userIds: userIds };
}

export default function (data) {
    const userIndex = (__VU - 1) % data.userIds.length;
    const userId = data.userIds[userIndex];

    console.log(`[VU ${__VU}] Starting rate limit validation for user: ${userId}`);

    let requestsWithinLimit = 0;
    let rateLimitHits = 0;

    // Phase 1: Send 10 consecutive requests rapidly
    // Rate limit: 5 requests per 10 seconds
    // Expected: First 5 succeed (200/409), next 5 get 429
    for (let i = 1; i <= 10; i++) {
        const holdPayload = JSON.stringify({
            userId: userId,
            seatIds: [i], // Use different seat IDs to avoid same-seat conflicts
        });

        const res = http.post(`${BASE_URL}/api/shows/1/seats/hold`, holdPayload, {
            headers: { 'Content-Type': 'application/json' },
            timeout: '10s',
        });

        if (i <= 5) {
            // First 5 requests should NOT get 429
            if (res.status === 429) {
                rateLimitFalsePositive.add(1);
                console.log(`[VU ${__VU}] FALSE POSITIVE! Request ${i} got 429 but should be within limit`);
            } else if (res.status === 200 || res.status === 409 || res.status === 400) {
                successWithinLimit.add(1);
                requestsWithinLimit++;
            }
        } else {
            // Requests 6-10 should get 429
            if (res.status === 429) {
                rateLimitTriggered.add(1);
                rateLimitHits++;
            } else {
                console.log(`[VU ${__VU}] Request ${i} expected 429 but got ${res.status}`);
            }
        }

        // Minimal delay between requests (100ms)
        sleep(0.1);
    }

    console.log(`[VU ${__VU}] Phase 1 complete: ${requestsWithinLimit} within limit, ${rateLimitHits} rate limited`);

    // Phase 2: Wait for rate limit to reset (10 seconds + buffer)
    console.log(`[VU ${__VU}] Waiting 11 seconds for rate limit reset...`);
    sleep(11);

    // Phase 3: Verify rate limit has reset
    const resetPayload = JSON.stringify({
        userId: userId,
        seatIds: [100], // Use different seat ID
    });

    const resetRes = http.post(`${BASE_URL}/api/shows/1/seats/hold`, resetPayload, {
        headers: { 'Content-Type': 'application/json' },
        timeout: '10s',
    });

    if (resetRes.status === 200 || resetRes.status === 409 || resetRes.status === 400) {
        rateLimitReset.add(1);
        console.log(`[VU ${__VU}] Rate limit reset confirmed (status: ${resetRes.status})`);
    } else if (resetRes.status === 429) {
        console.log(`[VU ${__VU}] Rate limit NOT reset after 11s (unexpected 429)`);
    } else {
        console.log(`[VU ${__VU}] Unexpected status after reset wait: ${resetRes.status}`);
    }
}

export function handleSummary(data) {
    const metrics = data.metrics;

    let summary = '\n';
    summary += '╔══════════════════════════════════════════════════════════════╗\n';
    summary += '║              RATE LIMITING VALIDATION TEST RESULTS           ║\n';
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += `║ Success Within Limit:       ${String(metrics.success_within_limit?.values?.count || 0).padStart(30)} ║\n`;
    summary += `║ Rate Limit Triggered (429): ${String(metrics.rate_limit_triggered?.values?.count || 0).padStart(30)} ║\n`;
    summary += `║ Rate Limit Reset Verified:  ${String(metrics.rate_limit_reset?.values?.count || 0).padStart(30)} ║\n`;
    summary += '╠══════════════════════════════════════════════════════════════╣\n';
    summary += `║ FALSE POSITIVES (MUST BE 0):${String(metrics.rate_limit_false_positive?.values?.count || 0).padStart(30)} ║\n`;
    summary += '╠══════════════════════════════════════════════════════════════╣\n';

    const falsePositives = metrics.rate_limit_false_positive?.values?.count || 0;
    const rateLimitCount = metrics.rate_limit_triggered?.values?.count || 0;

    if (falsePositives === 0 && rateLimitCount >= 10) {
        summary += '║ STATUS: ✅ PASS - Rate Limiting working correctly            ║\n';
    } else {
        summary += '║ STATUS: ❌ FAIL - Rate Limiting issues detected              ║\n';
    }

    summary += '╚══════════════════════════════════════════════════════════════╝\n';

    return {
        'stdout': summary,
    };
}
