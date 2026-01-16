# Redis 분산 락 개선 작업 요약

## 개요
좌석 예약 시스템의 Redis 분산 락 동시성 테스트 실패 문제를 해결하고, Multi-Lock 병렬 처리 테스트를 추가했습니다.

---

## 작업 내역

### Phase 1: 동시성 테스트 활성화 (완료)

#### 문제
- `@Testcontainers` 어노테이션 누락으로 Redis 컨테이너가 자동 시작되지 않음
- `RedissonClient` Bean 생성 실패

#### 해결
| 파일 | 변경 내용 |
|------|----------|
| `SeatConcurrencyTest.java` | `@Testcontainers` 추가, `@Import(TestRedisConfiguration.class)` 제거 |
| `SeatConcurrencyTest.java` | `@AfterEach` 데이터 정리 메서드 추가 |
| `TestRedisConfiguration.java` | 삭제 (불필요) |
| `application-test.yml` | Spring Cloud 호환성 검증 비활성화, CircuitBreaker 테스트 설정 추가 |

---

### Phase 2: Multi-Lock 테스트 추가 (완료)

#### 배경
기존 구현에서 Multi-Lock이 이미 적용되어 있었으나, 이를 검증하는 테스트가 없었음.

**기존 Multi-Lock 구현 (DistributedLockAspect.java:55-76)**
```java
if (keyValue instanceof Collection<?> keys) {
    // Multi-Lock: 데드락 방지를 위해 정렬 후 락 획득
    List<String> sortedKeys = keys.stream()
        .map(k -> REDISSON_LOCK_PREFIX + "seat:" + k)
        .sorted()
        .toList();

    RLock multiLock = redissonClient.getMultiLock(
        sortedKeys.stream()
            .map(redissonClient::getLock)
            .toArray(RLock[]::new)
    );
    return executeWithLock(multiLock, ...);
}
```

#### 추가된 테스트
**파일:** `SeatConcurrencyTest.java`

```java
@Test
@DisplayName("같은 공연의 서로 다른 좌석에 대한 동시 임시 배정 요청은 모두 성공한다")
void holdSeats_for_different_seats_same_show_all_succeed()
```

**검증 내용:**
- 동일 공연, 서로 다른 좌석 → 병렬 처리 가능
- 좌석별 개별 락 (`LOCK:seat:{seatId}`)으로 서로 블로킹되지 않음

---

## 테스트 커버리지

| 시나리오 | 공연 | 좌석 | 예상 결과 | 테스트 |
|----------|------|------|-----------|--------|
| 동일 좌석 경쟁 | 동일 | 동일 | 1명만 성공 | `holdSeats_concurrency_only_one_succeeds` |
| 다른 공연 | 다름 | 다름 | 모두 성공 | `holdSeats_for_different_shows_all_succeed` |
| **같은 공연, 다른 좌석** | 동일 | 다름 | 모두 성공 | `holdSeats_for_different_seats_same_show_all_succeed` (신규) |

---

## 이미 구현된 기능 확인

| 기능 | 상태 | 위치 |
|------|------|------|
| Watchdog 모드 (leaseTime=-1) | ✅ | `DistributedLock.java:18`, `DistributedLockAspect.java:86-91` |
| InterruptedException 처리 | ✅ | `DistributedLockAspect.java:107` |
| SpEL Parser 캐싱 | ✅ | `CustomSpringELParser.java:12,24` |
| Multi-Lock 지원 | ✅ | `DistributedLockAspect.java:55-76` |
| Circuit Breaker | ✅ | `DistributedLockAspect.java:46-48` |
| 메트릭 (hold_time, timeout 등) | ✅ | `DistributedLockAspect.java:136-162` |

---

## 수정된 파일 목록

### Phase 1
- `src/test/java/org/datarize/show_reservation/application/SeatConcurrencyTest.java`
- `src/test/java/org/datarize/show_reservation/config/TestRedisConfiguration.java` (삭제)
- `src/test/resources/application-test.yml`

### Phase 2
- `src/test/java/org/datarize/show_reservation/application/SeatConcurrencyTest.java`

---

## 검증 방법

```bash
./gradlew test --tests "SeatConcurrencyTest"
```

### 결과
```
BUILD SUCCESSFUL
3 tests passed:
- holdSeats_concurrency_only_one_succeeds
- holdSeats_for_different_shows_all_succeed
- holdSeats_for_different_seats_same_show_all_succeed
```

---

## application-test.yml 추가 설정

```yaml
spring:
  cloud:
    compatibility-verifier:
      enabled: false

resilience4j:
  circuitbreaker:
    instances:
      redisLock:
        slidingWindowSize: 100
        failureRateThreshold: 100
        waitDurationInOpenState: 1s
        permittedNumberOfCallsInHalfOpenState: 100
        automaticTransitionFromOpenToHalfOpenEnabled: true
```

---

## 결론
Redis 분산 락 동시성 테스트가 정상적으로 동작하며, Multi-Lock을 통한 좌석별 병렬 처리가 올바르게 구현되어 있음을 검증했습니다.
