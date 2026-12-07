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

> **기준일:** 2026년 12월 7일 (월)  
> **현재 상태:** **1주차(1~5일차) 골격·인프라·자동화 기반 완료 → 2주차 실기능·성능·보안 고도화 진입**

### 3.1 1주차 진행 내역 (완료)

| 일차 | 구분 | 주요 작업 내용 | 상태 | 비고 / 산출물 |
| :--- | :--- | :--- | :---: | :--- |
| **1일차 (월)** | **환경 & 규칙 세팅** | • GitHub 저장소 초기화 및 Gradle 멀티 모듈 구조 정의<br>• macOS + JetBrains + Gemini API 에이전트 연동<br>• `AGENT_GUIDE.md` 작성 및 초기 커밋 | **완료** | `AGENT_GUIDE.md` 기준선 수립 |
| **2일차 (화)** | **모듈 골격 & 빌드 정비** | • 6개 모듈 기본 설정(`build.gradle`, `application.yml`, 메인 클래스) 구성<br>• `java-library` / `api()` 의존성 및 `biztalk-engine` 빌드 이슈 해결<br>• `.gitignore` 반영 및 2일차 기준점 커밋 | **완료** | 6개 모듈 컴파일 통과 및 커밋 완료 |
| **3일차 (수)** | **핵심 도메인 & MQ 구현** | • `org.example.pspotl.*` 등 잔여 비표준 패키지 정리 (`com.biztalk.*` 통일)<br>• `biztalk-mockserver` 채널별 발송 응답 시뮬레이션 구현<br>• `biztalk-core` / `biztalk-api` 메시지 발행 구현<br>• `biztalk-engine` Consumer, Redis 멱등성(`SETNX`/TTL), Resilience4j 적용 | **완료** | 6개 모듈 핵심 로직 구현 완료 |
| **4일차 (목)** | **재시도 · 웹훅 · 비교** | • `biztalk-retry` 지연 재발행 / DLT 격리 파이프라인 구현<br>• `biztalk-webhook` 발송 결과 콜백 처리 구현<br>• Kafka vs RabbitMQ 동작 및 처리 특성 비교 정리 | **완료** | 4일차 작업 변경분 컴파일 통과 확인 |
| **5일차 (금)** | **인프라 · 자동화 · 문서** | • Docker Compose(Kafka KRaft 포함) 및 Minikube 매니페스트 정비<br>• Prometheus / Grafana 메트릭 연동 및 Actuator 노출 최적화<br>• 자동 기동·테스트 셸 스크립트 및 `AGENT_GUIDE.md` 검증 규칙 반영 | **완료** | 1주차 최종 검증 및 문서화 완료 |

### 3.2 2주차 고도화 계획 (진행 예정)

| 단계 | 목표 | 주요 작업 내용 |
| :--- | :--- | :--- |
| **1단계** | **E2E 실기능 연결** | `API → Engine → Receiver(MockServer) → Webhook / Retry` 실제 이벤트 흐름 및 상태 전이 완성 |
| **2단계** | **성능 & 브로커 비교** | Kafka vs RabbitMQ 동일 워크로드 처리량·지연·재시도/DLQ 벤치마크 비교 |
| **3단계** | **보안 & 장애 복구** | 웹훅 HMAC 서명 검증, 민감정보 로그 마스킹, 서킷 브레이커·장애 격리 검증 |
| **4단계** | **자동 검증 & 리포트** | 자동화 셸 스크립트 기반 E2E 검증 및 아키텍처 트레이드오프 정리 |

---

## 4. Kafka 기반 연계 아키텍처 · 성능 · 보안 설계 방향

### 4.1 `API → Engine → Webhook → Retry → Receiver` 연계 패턴
- **토픽 분리:** `biztalk.send.requested`(발송 요청), `biztalk.send.retry`(지연 재시도), `biztalk.send.dlq`(최종 실패 격리), `biztalk.webhook.events`(수신/콜백 결과) 단위로 책임 분리
- **파티션 키 전략:** `messageId` 또는 `userId`를 메시지 Key로 지정하여 동일 대상의 처리 순서를 보장하고 파티션 병렬성 확보
- **성능 및 확장성:**
  - Consumer(`Engine` / `Receiver`) 진입 시 Redis `SETNX` + TTL로 `messageId` 기반 멱등성 보장
  - 정책/스로틀링(`Engine`)과 외부 벤더 호출(`Receiver` 어댑터)을 분리하여 외부 지연에 따른 소비 루프 블로킹 방지
  - Resilience4j(`RateLimiter`, `CircuitBreaker`) 및 `retryCount` 기반 백오프 재발행으로 장애 전파 차단

### 4.2 보안 강화 포인트
- **전송 및 브로커 인증/인가:** Kafka 프로듀서·컨슈머 구간 TLS(`SSL`) 및 SASL(`SCRAM-SHA-512`) 적용, 서비스별 토픽 단위 ACL(`Read`/`Write`) 분리
- **웹훅 무결성 검증:** `biztalk-webhook` 수신 시 HMAC 서명(`X-Signature`) 및 타임스탬프 허용 윈도우 검증으로 위조·재생 공격 차단
- **민감정보 및 시크릿 보호:** 수신번호(`receiverNum`), 인증 토큰, API 키의 로그 마스킹 처리 및 환경변수/Secret 분리 관리

---

## 5. Kafka vs RabbitMQ 비교·실행 요약

| 특성 | Kafka (Spring Kafka) | RabbitMQ (Spring AMQP) |
| :--- | :--- | :--- |
| **아키텍처** | 분산 로그 저장소 (Pull 모델) | 메시지 브로커 (Push 모델) |
| **적합한 유즈케이스** | 대용량 이력 로그, 대규모 스트림 처리 | 복잡한 라우팅, 실시간 개별 메시지 처리 |
| **재시도 전략** | Retry Topic / DLT 기반 비동기 재시도 | Dead Letter Exchange (DLX) 기반 처리 |
| **확장성** | 파티션 기반 높은 수평 확장성 | 클러스터 구성 및 큐 복제로 확장 가능 |

### 실행 및 모니터링 가이드
- **자동화 스크립트 실행 (권장):** `./scripts/compose-test.sh` (또는 `infra/` 하위 자동 기동·헬스체크 스크립트 실행)
- **수동 실행:** `docker compose up -d`
- **모니터링 포트:**
  - **RabbitMQ Management:** `http://localhost:15672`
  - **Prometheus:** `http://localhost:9090`
  - **Grafana:** `http://localhost:3000`
- **메트릭 엔드포인트:** 각 모듈별 `http://localhost:808x/actuator/prometheus`

---

## 6. AI 에이전트 운용 원칙 (`AGENT_GUIDE.md` 요약)
- **범위 제한:** 한 번에 1~2개 모듈 또는 1개 책임 단위로 분할 요청하여 `429`/`503` 오류 및 중복 탐색 방지
- **명령 Budget:** `./gradlew` 빌드 명령은 명시된 검증 턴에서만 최대 1~2회 실행
- **자동화 스크립트 검증:** 기동·헬스체크·기본 테스트 정상 여부 확인 시 자동화 셸 스크립트를 우선 수행
- **패키지 규약:** 모든 신규 및 수정 코드는 `com.biztalk.*` 하위 패키지만 사용

---

## 7. 향후 MSA 확장 토이 프로젝트 & 2027 자기개발 로드맵

### 7.1 MSA 기반 확장 트랙
- **트랙 A · 메시징·이벤트 플랫폼:** UMS 알림 발송, 웹훅 딜리버리 게이트웨이, Outbox/CDC 파이프라인, DLQ 운영 시스템
- **트랙 B · 대용량 파일 전송 & 미디어 처리:** 멀티파트/청크 업로드, Presigned URL 스토리지 연동, 비동기 변환 워커 큐, 무결성(`SHA-256`) 검증
- **트랙 C · 음악·미디어 스트리밍 서비스:** 메타데이터/플레이리스트 API, HTTP `Range` 기반 스트리밍, Kafka 재생 이벤트 수집 및 추천/이력 집계
- **트랙 D · 커머스/정산 도메인:** Redis 분산 락 기반 재고 제어, 주문·결제 이벤트 흐름, 정산 배치 및 감사 로그

### 7.2 2027년 자기개발 로드맵
- **2026.12:** `biztalk-system` 2주차(E2E 실기능, Kafka/RabbitMQ 비교, 보안 강화, 자동 검증) 마무리 및 아키텍처 문서화
- **2027 Q1:** Kafka 보안(SASL/TLS)·멱등성 심화 및 **대용량 파일 전송** 또는 **스트리밍** MSA 토이 프로젝트 1차 구축
- **2027 Q2:** Prometheus/Grafana 알람, 분산 추적(Tracing), k6 부하 테스트 기반 병목 튜닝 실습
- **2027 Q3~Q4:** 추가 도메인 모듈 연계, 장애 대응(Runbook/Postmortem) 정리 및 포트폴리오·이력서 반영