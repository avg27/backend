# 코드 지도

기본 경로는 `src/main/java/io/github/avg27/recovery/`다. Java 21을 쓰며 버전은 `build.gradle.kts`의 toolchain과 CI에 고정돼 있다.

## 경보가 저장되는 순서

`POST /webhooks/grafana` → `incident/GrafanaWebhookController`(토큰 확인) → `incident/IncidentService`(경보별로 나누고 한 트랜잭션으로 저장) → `incident/IncidentRepository`(SQL)

| 테이블 | 내용 |
| --- | --- |
| `incident` | 장애. 고유 키 `uq_incident_identity`가 중복 등록을 막는다 |
| `alert_raw` | 받은 경보 원본. 중복 경보도 모두 남긴다 |
| `outbox_event` | 전송 대기 기록. `published_at`이 비어 있으면 발행 전이다 |

## 구현 상태

| 기능 | 상태 | 위치 |
| --- | --- | --- |
| 경보 수신, 인증, 중복 구분 (FR-01) | 됨 | `incident/` |
| 장애 목록과 상세 조회 | 기본 정보만 됨. 필터와 조회 권한 검증은 없음 | `incident/IncidentController` |
| Redis 발행과 30초 집계 (FR-02) | 없음. 전송 대기 기록만 저장 | — |
| 근거 수집과 원인 분석 (FR-03) | 없음 | `analysis/`는 빈 패키지 |
| 승인, 롤백, 복구 확인 (FR-05~07) | 없음 | `action/`은 빈 패키지 |

## 헷갈리기 쉬운 점

- 경보가 해제돼도 `status`는 `DETECTED` 그대로다. `alert_resolved_at`만 채운다. 서비스 정상화는 실제 주문과 오류율로 따로 판정해야 한다.
- 이미 적용된 Flyway 파일은 고치지 않는다. 구조를 바꿀 때는 `src/main/resources/db/migration/`에 다음 번호로 추가한다.
- DB 접근은 `JdbcClient`와 SQL로 한다. JPA 의존성은 있지만 엔티티는 없다.
- `GRAFANA_WEBHOOK_TOKEN`이 비어 있으면 모든 웹훅을 거부한다.
