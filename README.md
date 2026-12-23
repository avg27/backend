# backend

장애 대응 백엔드예요. Grafana 경보를 받아 장애를 기록하고, AI 분석을 요청하고, 승인된 조치만 실행해요.

- 기술: Java 21 · Spring Boot 4.2 · PostgreSQL 18 · Flyway
- 전체 기획: [avg27/docs](https://github.com/avg27/docs)
- 전체 실행: [avg27/infra](https://github.com/avg27/infra)

## 실행

```bash
cp .env.example .env        # DB 접속 정보 입력
./gradlew bootRun
./gradlew test
```

- 웹훅 수신: `POST /webhooks/grafana` (`Authorization: Bearer $GRAFANA_WEBHOOK_TOKEN`)
- 장애 조회: `GET /incidents`, `GET /incidents/{id}`
- 헬스체크: `GET /actuator/health`
- API 문서: `GET /swagger-ui.html` · 계약 파일: `GET /v3/api-docs`

## 패키지 구조

| 패키지 | 역할 |
|---|---|
| `incident` | Grafana 웹훅 수신, 장애 등록, 중복 구분 |
| `analysis` | 민감 정보 마스킹, LLM 호출, 인용 검증 |
| `action` | 승인·롤백, 상태 전이, 중복 실행 방지 |
| `common` | 공통 설정, 오류 응답, 감사 로그 |

## 샘플 구현 범위

- 됨: FR-EVT-01, FR-EVT-03, FR-EVT-07, NFR-SEC-04(Grafana 웹훅 인증)
- 일부: FR-EVT-02 (원본과 전송 대기 기록까지 저장, Redis Streams 발행은 아직)
- 아직: 조회 권한 검증(NFR-SEC-03). 그래서 포트는 `127.0.0.1`에만 열어요.
- 테스트는 Testcontainers로 PostgreSQL을 띄우므로 Docker가 필요해요.

## 규칙

- `main` 직접 push 금지, PR + CI 통과 후 Squash merge
- 비밀값은 `.env`에만 두고 커밋하지 않아요
