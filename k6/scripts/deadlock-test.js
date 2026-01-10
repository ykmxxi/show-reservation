/**
 * 좌석 임시 배정 데드락 검증 테스트
 * 
 * 목적: 다중 좌석 요청 시 데드락이 발생하지 않는지 검증
 * 
 * 시나리오:
 * - 여러 사용자가 겹치는 좌석 세트를 동시에 요청
 * - 예: A→[1,2,3], B→[2,3,4], C→[3,4,5]
 * - ID 정렬 덕분에 데드락 없이 순차 처리되어야 함
 * 
 * 실행: k6 run --vus 20 --duration 30s k6/scripts/deadlock-test.js
 */

import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter, Rate, Trend } from 'k6/metrics';

// 커스텀 메트릭
const holdSuccess = new Counter('hold_success');
const holdConflict = new Counter('hold_conflict');
const holdTimeout = new Counter('hold_timeout');
const holdError = new Counter('hold_error');
const holdDuration = new Trend('hold_duration_ms');

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const SHOW_ID = __ENV.SHOW_ID ? parseInt(__ENV.SHOW_ID) : 1;

// 테스트할 좌석 ID 범위 (겹치는 요청 생성)
const SEAT_ID_START = __ENV.SEAT_START ? parseInt(__ENV.SEAT_START) : 1;
const SEAT_ID_END = __ENV.SEAT_END ? parseInt(__ENV.SEAT_END) : 10;

export const options = {
    scenarios: {
        // 지속적인 동시 요청으로 데드락 유발 시도
        deadlock_stress: {
            executor: 'constant-vus',
            vus: 20,
            duration: '30s',
        },
    },
    thresholds: {
        // 데드락으로 인한 타임아웃은 없어야 함
        hold_timeout: ['count==0'],
        // 에러율 10% 미만
        hold_error: ['rate<0.1'],
        // p95 응답시간 3초 이내 (락 타임아웃)
        hold_duration_ms: ['p(95)<3000'],
    },
};

export function setup() {
    console.log('=== 데드락 검증 테스트 시작 ===');
    console.log(`좌석 범위: ${SEAT_ID_START} ~ ${SEAT_ID_END}`);
    
    // 사용 가능한 좌석 확인
    const seatsRes = http.get(`${BASE_URL}/api/shows/${SHOW_ID}/seats`);
    if (seatsRes.status === 200) {
        const seats = JSON.parse(seatsRes.body);
        const availableInRange = seats.filter(
            s => s.id >= SEAT_ID_START && s.id <= SEAT_ID_END && s.status === 'AVAILABLE'
        );
        console.log(`테스트 범위 내 사용 가능 좌석: ${availableInRange.length}개`);
    }
    
    return { showId: SHOW_ID };
}

/**
 * 겹치는 좌석 세트 생성
 * VU 번호에 따라 시작점을 다르게 하여 겹치는 좌석 요청 생성
 */
function generateOverlappingSeatIds(vuId, iterCount) {
    const offset = (vuId + iterCount) % (SEAT_ID_END - SEAT_ID_START - 1);
    const startId = SEAT_ID_START + offset;
    
    // 3개의 연속 좌석 선택 (겹침 유발)
    const seatIds = [];
    for (let i = 0; i < 3 && (startId + i) <= SEAT_ID_END; i++) {
        seatIds.push(startId + i);
    }
    
    return seatIds;
}

export default function (data) {
    const uniqueUserId = `deadlock_user_${__VU}_${__ITER}_${Date.now()}`;
    
    // 1. 사용자 등록
    const userPayload = JSON.stringify({
        userId: uniqueUserId,
        name: `Deadlock Test User ${__VU}`,
        birthDate: '1990-01-01',
    });
    
    const userRes = http.post(`${BASE_URL}/api/users`, userPayload, {
        headers: { 'Content-Type': 'application/json' },
    });
    
    if (userRes.status !== 200 && userRes.status !== 201) {
        holdError.add(1);
        return;
    }
    
    // 2. 겹치는 좌석 세트로 임시 배정 요청
    const seatIds = generateOverlappingSeatIds(__VU, __ITER);
    
    const holdPayload = JSON.stringify({
        userId: uniqueUserId,
        seatIds: seatIds,
    });
    
    const startTime = Date.now();
    const holdRes = http.post(
        `${BASE_URL}/api/shows/${data.showId}/seats/hold`,
        holdPayload,
        {
            headers: { 'Content-Type': 'application/json' },
            timeout: '10s', // 락 타임아웃(3초)보다 넉넉하게
        }
    );
    const duration = Date.now() - startTime;
    holdDuration.add(duration);
    
    // 3. 결과 분류
    if (holdRes.status === 200) {
        holdSuccess.add(1);
    } else if (holdRes.status === 400 || holdRes.status === 409) {
        // 정상적인 동시성 제어로 인한 실패
        holdConflict.add(1);
    } else if (holdRes.status === 500) {
        // 데드락 또는 락 타임아웃 발생 가능성
        const body = holdRes.body || '';
        if (body.includes('Deadlock') || body.includes('deadlock')) {
            holdTimeout.add(1);
            console.error(`🔴 데드락 감지! VU ${__VU}, 좌석: ${seatIds.join(',')}`);
        } else if (body.includes('timeout') || body.includes('Timeout')) {
            holdTimeout.add(1);
            console.warn(`⚠️ 락 타임아웃! VU ${__VU}, 좌석: ${seatIds.join(',')}, ${duration}ms`);
        } else {
            holdError.add(1);
            console.error(`❌ 서버 에러: ${body.substring(0, 200)}`);
        }
    } else {
        holdError.add(1);
    }
    
    // 짧은 대기 후 다음 요청
    sleep(0.1);
}

export function teardown(data) {
    console.log('\n=== 데드락 검증 테스트 완료 ===');
    console.log('\n검증 쿼리 (MySQL):');
    console.log('  -- 데드락 발생 여부 확인');
    console.log('  SHOW ENGINE INNODB STATUS;');
    console.log('  -- LATEST DETECTED DEADLOCK 섹션 확인');
    console.log('\n  -- 현재 락 대기 상태 확인');
    console.log('  SELECT * FROM information_schema.innodb_trx;');
    console.log('  SELECT * FROM information_schema.innodb_lock_waits;');
}
