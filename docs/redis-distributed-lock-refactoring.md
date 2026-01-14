# 좌석 임시 배정 로직 개선: DB 비관적 락에서 Redis 분산 락으로 전환

## 1. 배경 및 목적

기존 `좌석 임시 배정` 로직은 MySQL의 비관적 락(Pessimistic Lock)을 사용하여 동시성 문제를 해결했습니다. 하지만 부하 테스트 결과, 동시에 많은 사용자가 좌석 선점을 시도할 경우 DB 커넥션 풀이 빠르게 고갈되어 시스템 전체 성능에 병목을 일으키는 한계가 발견되었습니다.

이 문제를 해결하고 시스템의 확장성과 안정성을 높이기 위해, 락 관리 주체를 DB에서 외부의 인메모리 저장소인 **Redis**로 이전하는 리팩토링을 진행했습니다.

## 2. 핵심 아키텍처 변경: "Lock then Transaction"

가장 중요한 변경점은 **트랜잭션과 락의 순서**를 조정한 것입니다.

- **AS-IS (기존)**: `트랜잭션 시작` -> `비관적 락 획득` -> `비즈니스 로직` -> `트랜잭션 커밋/롤백`
  - 문제점: 트랜잭션이 끝날 때까지 DB 커넥션과 락을 모두 점유하여 병목 발생
- **TO-BE (개선)**: `분산 락 획득` -> `새로운 트랜잭션 시작` -> `비즈니스 로직` -> `트랜잭션 커밋/롤백` -> `분산 락 해제`
  - 기대효과: DB 커넥션은 실제 비즈니스 로직을 처리하는 짧은 시간 동안만 점유되므로, 락 경합이 심해도 DB 부하가 최소화됩니다.

## 3. 주요 구현 내용

### 3.1. 분산 락 인프라 구축 (AOP 활용)

비즈니스 코드의 변경을 최소화하고 락 로직을 분리하기 위해 Spring AOP를 활용했습니다.

- **`@DistributedLock` 어노테이션**:
  - 락을 적용할 메서드에 선언적으로 사용할 수 있는 커스텀 어노테이션을 생성했습니다.
  - `key`, `waitTime`(락 획득 대기 시간), `leaseTime`(락 자동 해제 시간) 등의 속성을 포함합니다.

- **`DistributedLockAspect`**:
  - `@DistributedLock`이 붙은 메서드를 감지하여 Redisson 클라이언트로 락을 획득하고 해제하는 공통 로직을 수행합니다.
  - 락 획득 실패 시 커스텀 예외(`LockAcquisitionFailedException`)를 발생시켜 일관된 예외 처리를 지원합니다.

### 3.2. Facade 계층 도입으로 관심사 분리

락 획득 로직과 실제 좌석 배정 비즈니스 로직을 명확히 분리하기 위해 `SeatFacade`를 도입했습니다.

```java
// SeatFacade.java
@Component
public class SeatFacade {
    private final SeatService seatService;

    @DistributedLock(key = "'show:' + #showId") // 1. 락 획득 (AOP)
    public HoldSeatResponse holdSeats(Long showId, HoldSeatRequest request) {
        // 2. 실제 비즈니스 로직 위임
        return seatService.holdSeats(showId, request);
    }
}

// SeatService.java
@Service
public class SeatService {
    // 3. 별도의 트랜잭션으로 비즈니스 로직 처리
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public HoldSeatResponse holdSeats(Long showId, HoldSeatRequest request) {
        // ... 순수 비즈니스 로직 ...
    }
}
```

- `SeatController`는 `SeatFacade`를 호출합니다.
- `SeatFacade`의 메서드에서 AOP를 통해 락을 먼저 획득합니다.
- 락 획득에 성공하면, `Propagation.REQUIRES_NEW` 속성이 적용된 `SeatService`의 메서드를 호출하여 새로운 트랜잭션을 시작합니다.
- `SeatService`의 트랜잭션이 완료된 후, AOP의 `finally` 블록에서 락을 최종적으로 해제합니다.

### 3.3. 기존 코드 리팩토링

- **`SeatService`**: DB 비관적 락과 관련된 모든 코드(`@Lock`, `entityManager.detach` 등)를 제거하고 순수 비즈니스 로직만 남겼습니다.
- **`SeatRepository`**: 비관적 락을 사용하던 `findAllByIdForUpdateNoWait` 메서드를 삭제했습니다.
- **`GlobalExceptionHandler`**: `LockAcquisitionFailedException` (409 Conflict), `SeatAlreadyTakenException` (409 Conflict)에 대한 예외 처리 핸들러를 추가하여 클라이언트에게 명확한 피드백을 제공하도록 개선했습니다.

## 4. 의존성 및 설정 추가

- `build.gradle.kts`: `redisson-spring-boot-starter`, `spring-boot-starter-aop` 의존성을 추가했습니다.
- `application.yml`: Redisson이 사용할 Redis 서버의 주소를 설정했습니다.

## 5. 기대 효과 및 모니터링

- **성능 향상**: DB 커넥션 점유 시간이 최소화되어, 동일 시간당 더 많은 좌석 예약 요청을 처리할 수 있습니다.
- **안정성 확보**: 특정 좌석에 대한 경합이 전체 DB 서비스에 영향을 미치지 않도록 격리됩니다.
- **측정 가능한 지표**: `락 획득 성공률`, `락 대기 시간` 등의 메트릭을 Prometheus로 수집하여 시스템의 동시성 상태를 정량적으로 모니터링할 수 있는 기반을 마련했습니다.
