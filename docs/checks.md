# 확인 방법

```bash
./gradlew check
```

테스트가 Testcontainers로 PostgreSQL 18.7을 띄우므로 Docker가 켜져 있어야 한다.

| 바꾼 곳 | 확인할 테스트 |
| --- | --- |
| 웹훅, 장애 등록, 조회 | `src/test/java/io/github/avg27/recovery/incident/GrafanaWebhookControllerTest.java` |
| DB 구조 | 같은 테스트가 빈 DB에 마이그레이션을 처음부터 적용한다 |

## 새 기능을 추가할 때

- 테스트 이름 끝에 요구사항 ID를 붙인다. 예: `같은_경보를_동시에_100번_보내도_장애는_1건이다_FR_EVT_03`
- 승인과 롤백은 동시 요청, 만료, 버전 변경을 함께 시험한다. 기대 결과는 [인수 테스트](https://github.com/avg27/docs/blob/main/verification/acceptance-tests.md) AT-08~12에 있다.
- API 응답이 바뀌면 [연동 규격](https://github.com/avg27/docs/blob/main/contracts/openapi.yaml)도 맞춘다.
