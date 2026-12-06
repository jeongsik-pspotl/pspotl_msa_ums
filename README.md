# biztalk-system

**Kafka vs RabbitMQ 메시지 큐 비교·검증용 UMS (Alimtalk, PUSH, SMS, LMS) 프로토타입**

---

## 1. 프로젝트 개요 (Project Overview)
- **목표:** 대용량 UMS(알림톡, PUSH, SMS, LMS) 워크로드 환경에서 **Kafka vs RabbitMQ**의 처리 성능, 멱등성 제어, 스로틀링 및 장애 격리 동작을 비교·검증하는 프로토타입 구축
- **개발 방식:** macOS + JetBrains IDE 환경에서 Gemini API 기반 AI 에이전트 자동화 활용 (주 5일, 일 1시간 단위 점진적 개발)
- **패키지 표준:** `com.biztalk.*` 단일 루트 패키지 체계 적용

### 기술 스택 (Tech Stack)
- **Language & Framework:** Java 17+, Spring Boot 3.2.x
- **Messaging & Cache:** Spring Kafka, Spring AMQP (비교 기준선), Spring Data Redis (`SETNX` / TTL 멱등성)
- **Resilience & Observability:** Resilience4j (`RateLimiter`, `CircuitBreaker`), Prometheus, Grafana
- **Infra:** Docker Compose, Minikube (Kubernetes)

---

## 2. 멀티 모듈 구조 (Multi-Module Architecture)

| 모듈명 | 기본 패키지 | 포트 | 주요 역할 |
| :--- | :--- | :---: | :--- |
| **`biztalk-core`** | `com.biztalk.core.*` | - | 공통 도메인 DTO (`BizTalkMessage`, `ChannelType`), 상수 및 공통 메시징 설정 |
| **`biztalk-api`** | `com.biztalk.api.*` | `8080` | REST API Gateway / Producer (`POST /api/v1/messages/send`), 요청 검증 및 메시지 발행 |
| **`biztalk-engine`** | `com.biztalk.engine.*` | `8081` | 메시지 Consumer 워커, Redis 멱등성 검증(`SETNX`/TTL), Resilience4j 제어, Mock 벤더 발송 |
| **`biztalk-webhook`** | `com.biztalk.webhook.*` | `8082` | 외부 벤더 비동기 발송 결과 콜백(성공/실패 사유) 수신 REST 엔드포인트 |
| **`biztalk-retry`** | `com.biztalk.retry.*` | `8083` | 지연 재발행(Backoff / Retry Topic 또는 DLQ) 및 최종 실패 격리 처리 |
| **`biztalk-mockserver`** | `com.biztalk.mockserver.*` | `8085` | 외부 발송 벤더(Alimtalk / APNs / FCM / SMS) 응답(`200 OK`, `429`, `500`, 지연 주입) 시뮬레이션 |

---

## 3. WBS 진행 현황 (Work Breakdown Structure)

> **기준일:** 2026년 12월 6일 (일)  
> **현재 상태:** **5일차 인프라 정비 및 최종 검증 완료**

| 일차 | 구분 | 주요 작업 내용 |           상태           | 비고 / 산출물 |
| :--- | :--- | :--- |:----------------------:| :--- |
| **1일차 (월)** | **환경 & 규칙 세팅** | • GitHub 저장소 초기화 및 Gradle 멀티 모듈 구조 정의<br>• macOS + JetBrains + Gemini API 에이전트 연동<br>• `AGENT_GUIDE.md` 작성 및 초기 커밋 |         **완료**         | `AGENT_GUIDE.md` 기준선 수립 |
| **2일차 (화)** | **모듈 골격 & 빌드 정비** | • 6개 모듈 기본 설정(`build.gradle`, `application.yml`, 메인 클래스) 구성<br>• `java-library` / `api()` 의존성 및 `biztalk-engine` 빌드 이슈 해결<br>• `.gitignore` 반영 및 2일차 기준점 커밋 |         **완료**         | 6개 모듈 컴파일 통과 및 커밋 완료 |
| **3일차 (수)** | **핵심 도메인 & MQ 구현** | • `org.example.pspotl.*` 등 잔여 비표준 패키지 정리 (`com.biztalk.*` 통일)<br>• `biztalk-mockserver` 채널별 발송 응답 시뮬레이션 구현<br>• `biztalk-core` / `biztalk-api` 메시지 발행 구현<br>• `biztalk-engine` Consumer, Redis 멱등성(`SETNX`/TTL), Resilience4j 적용 |         **완료**         | 6개 모듈 핵심 로직 구현 완료 |
| **4일차 (목)** | **재시도 · 웹훅 · 비교** | • `biztalk-retry` 지연 재발행 / DLT 격리 파이프라인 구현<br>• `biztalk-webhook` 발송 결과 콜백 처리 구현<br>• Kafka vs RabbitMQ 동작 및 처리 특성 비교 정리 |         **완료**         | 4일차 작업 변경분 컴파일 통과 확인 |
| **5일차 (금)** | **인프라 · 검증 · 마무리** | • Docker Compose 및 Minikube 매니페스트 정비 (Webhook/Retry 추가)<br>• Prometheus / Grafana 메트릭 연동 및 Actuator 노출 최적화<br>• 전체 6개 모듈 최종 컴파일 통과 및 문서화 마무리 |         **완료**         | 최종 검증 및 문서 완결 |

---

## 4. Kafka vs RabbitMQ 비교·실행 요약

| 특성 | Kafka (Spring Kafka) | RabbitMQ (Spring AMQP) |
| :--- | :--- | :--- |
| **아키텍처** | 분산 로그 저장소 (Pull 모델) | 메시지 브로커 (Push 모델) |
| **적합한 유즈케이스** | 대용량 이력 로그, 대규모 스트림 처리 | 복잡한 라우팅, 실시간 개별 메시지 처리 |
| **재시도 전략** | Retry Topic / DLT 기반 비동기 재시도 | Dead Letter Exchange (DLX) 기반 처리 |
| **확장성** | 파티션 기반 높은 수평 확장성 | 클러스터 구성 및 큐 복제로 확장 가능 |

### 실행 및 모니터링 가이드
- **전체 실행:** `docker-compose up -d`
- **모니터링 포트:**
  - **RabbitMQ Management:** `http://localhost:15672`
  - **Prometheus:** `http://localhost:9090`
  - **Grafana:** `http://localhost:3000`
- **메트릭 엔드포인트:** 각 모듈별 `http://localhost:808x/actuator/prometheus`

---

## 5. AI 에이전트 운용 원칙 (`AGENT_GUIDE.md` 요약)
- **범위 제한:** 한 번에 1~2개 모듈 또는 1개 책임 단위로 분할 요청하여 `429`/`503` 오류 및 중복 탐색 방지
- **명령 Budget:** `./gradlew` 빌드 명령은 명시된 검증 턴에서만 최대 1~2회 실행
- **패키지 규약:** 모든 신규 및 수정 코드는 `com.biztalk.*` 하위 패키지만 사용
