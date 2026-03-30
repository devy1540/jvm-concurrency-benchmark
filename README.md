# JVM Concurrency Benchmark

Platform Thread, Virtual Thread, Kotlin Coroutine 세 가지 동시성 모델의 성능을 비교하는 벤치마크 프로젝트.

## 기술 스택

| 항목 | 버전 |
|------|------|
| JDK | Amazon Corretto 25 |
| Kotlin | 2.3.0 |
| Coroutines | 1.10.2 |
| Spring Boot | 4.0.4 |
| Gradle | Kotlin DSL |
| 모니터링 | Prometheus + Grafana |

## 프로젝트 구조

```
jvm-concurrency-benchmark/
├── common/            # 공통 인터페이스, 유틸리티 (ConcurrencyScenario, BenchmarkUtils)
├── virtual-thread/    # Platform Thread, Virtual Thread 구현 (Java)
├── coroutine/         # Kotlin Coroutine 구현
├── benchmark/         # CLI 벤치마크 러너
├── app/               # Spring Boot REST API + Prometheus 메트릭
├── monitoring/
│   ├── prometheus/    # Prometheus 설정
│   └── grafana/       # Grafana 대시보드 & 프로비저닝
└── docker-compose.yml # Prometheus + Grafana
```

## 벤치마크 시나리오

| 시나리오 | 설명 | 핵심 차이 |
|---------|------|----------|
| **I/O Bound** | `Thread.sleep(50ms)` / `delay(50ms)` | I/O 대기 시 스레드 점유 여부 |
| **CPU Bound** | `sum += i * i` 100,000회 반복 | CPU 연산은 모델 무관 |
| **High Concurrency** | `Thread.sleep(1ms)` / `delay(1ms)` x 10,000 | 컨텍스트 스위칭 오버헤드 |

## 실행 방법

### CLI 벤치마크

```bash
./gradlew -p benchmark run
```

### REST API + 모니터링

```bash
# 1. Prometheus + Grafana 실행
docker-compose up -d

# 2. Spring Boot 앱 실행
./gradlew -p app bootRun

# 3. 벤치마크 실행 (기본 파라미터)
curl http://localhost:8080/api/benchmark/run

# 4. 개별 시나리오
curl http://localhost:8080/api/benchmark/io
curl http://localhost:8080/api/benchmark/cpu
curl http://localhost:8080/api/benchmark/concurrency
```

### 모니터링 대시보드

- **Grafana**: http://localhost:3000 (admin / admin)
- **Prometheus**: http://localhost:9090

## 구현 비교

### Platform Thread

```java
// 고정 크기 스레드 풀 (CPU 코어 수)
var executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
```

### Virtual Thread

```java
// 태스크당 경량 스레드 생성, I/O 시 자동 unmount
var executor = Executors.newVirtualThreadPerTaskExecutor();
```

### Kotlin Coroutine

```kotlin
// Dispatcher 기반 스케줄링, delay()는 비블로킹
runBlocking {
    (1..taskCount).map { async(Dispatchers.IO) { delay(ioDelayMs) } }.awaitAll()
}
```

## 벤치마크 결과 (10,000 태스크 x 100회 평균)

| 시나리오 | Platform Thread | Virtual Thread | Coroutine |
|---------|:-:|:-:|:-:|
| **I/O Bound** 처리량 | 262 ops/s | **140K ops/s** | 86K ops/s |
| **I/O Bound** 소요시간 | 38.2s | **72.3ms** | 117ms |
| **CPU Bound** 처리량 | 383K ops/s | 385K ops/s | 378K ops/s |
| **CPU Bound** 소요시간 | 26.5ms | 26.1ms | 26.7ms |
| **High Concurrency** 처리량 | 11K ops/s | 358K ops/s | **1M ops/s** |
| **High Concurrency** 소요시간 | 917ms | 30.1ms | **9.44ms** |

## 수집 메트릭

`benchmark.throughput`, `benchmark.duration.ms`, `benchmark.latency.avg`, `benchmark.latency.p95`, `benchmark.latency.p99`, `benchmark.memory.mb`

태그: `approach` (Platform Thread / Virtual Thread / Coroutine), `scenario` (I/O Bound / CPU Bound / High Concurrency), `tasks`

## 관련 블로그 포스트

[Platform Thread vs Virtual Thread vs Coroutine - 10,000 태스크 벤치마크](https://devy1540.github.io/posts/sync-virtual-coroutine-benchmark)
