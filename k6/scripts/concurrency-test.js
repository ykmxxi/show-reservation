/**
 * 좌석 임시 배정 동시성 테스트
 * 
 * 목적: 동일 좌석에 대한 동시 요청 시 비관적 락이 정상 동작하는지 검증
 * 
 * 시나리오:
 * 1. 모든 VU가 동일한 좌석(TARGET_SEAT_ID)에 동시 임시 배정 요청
 * 2. 단 1명만 성공(200), 나머지는 실패(400/409) 해야 함
 * 3. DB에서 해당 좌석의 HELD 상태가 1건만 존재해야 함
 * 
 * 실행: k6 run --vus 50 --duration 10s k6/scripts/concurrency-test.js
 */

import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter, Rate, Trend } from 'k6/metrics';
import { SharedArray } from 'k6/data';

// 커스텀 메트릭
const holdSuccess = new Counter('hold_success');
const holdConflict = new Counter('hold_conflict');
const holdError = new Counter('hold_error');
const holdDuration = new Trend('hold_duration_ms');
const successRate = new Rate('hold_success_rate');

// 테스트 설정
const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const TARGET_SEAT_ID = __ENV.TARGET_SEAT_ID ? parseInt(__ENV.TARGET_SEAT_ID) : 1;
const SHOW_ID = __ENV.SHOW_ID ? parseInt(__ENV.SHOW_ID) : 1;

export const options = {
    scenarios: {
        // 시나리오 1: 동일 좌석 동시 요청 (Race Condition 검증)
        same_seat_race: {
            executor: 'shared-iterations',
            vus: 50,
            iterations: 50,
            maxDuration: '30s',
        },
    },
    thresholds: {
        // 성공은 정확히 1건이어야 함 (동시성 제어 정상 동작)
        hold_success: ['count==1'],
        // 나머지는 모두 conflict
        hold_conflict: ['count>=49'],
        // 에러는 없어야 함
        hold_error: ['count==0'],
        // 응답시간 p95 < 3초 (락 타임아웃 이내)
        hold_duration_ms: ['p(95)<3000'],
    },
};

export function setup() {
    console.log('=== 동시성 테스트 시작 ===');
    console.log(`대상 좌석 ID: ${TARGET_SEAT_ID}`);
    console.log(`공연 ID: ${SHOW_ID}`);
    
    // 테스트 전 좌석 상태 확인
    const seatsRes = http.get(`${BASE_URL}/api/shows/${SHOW_ID}/seats`);
    if (seatsRes.status === 200) {
        const seats = JSON.parse(seatsRes.body);
        const targetSeat = seats.find(s => s.id === TARGET_SEAT_ID);
        if (targetSeat) {
            console.log(`좌석 현재 상태: ${targetSeat.status}`);
            if (targetSeat.status !== 'AVAILABLE') {
                console.warn('⚠️ 좌석이 AVAILABLE 상태가 아닙니다. 테스트 결과가 정확하지 않을 수 있습니다.');
            }
        }
    }
    
    return { targetSeatId: TARGET_SEAT_ID, showId: SHOW_ID };
}

export default function (data) {
    const uniqueUserId = `race_user_${__VU}_${__ITER}_${Date.now()}`;
    
    // 1. 사용자 등록
    const userPayload = JSON.stringify({
        userId: uniqueUserId,
        name: `Race Test User ${__VU}`,
        birthDate: '1990-01-01',
    });
    
    const userRes = http.post(`${BASE_URL}/api/users`, userPayload, {
        headers: { 'Content-Type': 'application/json' },
        tags: { name: 'user_registration' },
    });
    
    if (userRes.status !== 200 && userRes.status !== 201) {
        console.log(`사용자 등록 실패 (VU ${__VU}): ${userRes.status}`);
        holdError.add(1);
        return;
    }
    
    // 2. 동일 좌석에 임시 배정 요청 (핵심 테스트)
    const holdPayload = JSON.stringify({
        userId: uniqueUserId,
        seatIds: [data.targetSeatId],
    });
    
    const startTime = Date.now();
    const holdRes = http.post(
        `${BASE_URL}/api/shows/${data.showId}/seats/hold`,
        holdPayload,
        {
            headers: { 'Content-Type': 'application/json' },
            tags: { name: 'seat_hold' },
        }
    );
    const duration = Date.now() - startTime;
    holdDuration.add(duration);
    
    // 3. 결과 분류
    if (holdRes.status === 200) {
        holdSuccess.add(1);
        successRate.add(true);
        console.log(`✅ VU ${__VU}: 임시 배정 성공 (${duration}ms)`);
    } else if (holdRes.status === 400 || holdRes.status === 409) {
        // 400: "이미 선택된 좌석이 있습니다" - 정상적인 동시성 제어
        holdConflict.add(1);
        successRate.add(false);
        console.log(`⛔ VU ${__VU}: 임시 배정 실패 - 경쟁 패배 (${duration}ms)`);
    } else {
        holdError.add(1);
        successRate.add(false);
        console.log(`❌ VU ${__VU}: 예상치 못한 에러 ${holdRes.status}: ${holdRes.body}`);
    }
}

export function teardown(data) {
    console.log('\n=== 동시성 테스트 완료 ===');
    console.log('예상 결과:');
    console.log('  - hold_success: 1 (단 한 명만 성공)');
    console.log('  - hold_conflict: 49 (나머지는 경쟁 패배)');
    console.log('  - hold_error: 0 (예외 없음)');
    console.log('\n검증 쿼리 (MySQL):');
    console.log(`  SELECT * FROM seat WHERE id = ${data.targetSeatId};`);
    console.log('  -- status가 HELD이고, held_by_user_id가 1명만 설정되어야 함');
}
