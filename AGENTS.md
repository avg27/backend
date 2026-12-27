# backend 작업 지침

## 공통 문서

이 저장소는 "AI 장애 분석과 복구 자동화" 프로젝트의 일부다. 장애 기록, 승인 확인, 롤백 실행 권한을 맡는 Spring Boot 백엔드다.

작업 전에 공통 지침 `../docs/AGENTS.md`를 먼저 읽고, 거기서 안내하는 문서 중 지금 작업에 필요한 것만 연다.
`docs` 저장소가 옆 폴더에 없으면 [avg27/docs](https://github.com/avg27/docs/blob/main/AGENTS.md)에서 읽는다. 읽지 못했다면 내용을 추측하지 말고 그 사실을 알린다.

이 저장소에서 자주 보는 문서:

- 기능별 요구사항: `../docs/features/README.md` ([링크](https://github.com/avg27/docs/blob/main/features/README.md))
- 상태 전이: `../docs/architecture/state-machine.md` ([링크](https://github.com/avg27/docs/blob/main/architecture/state-machine.md))
- 데이터 모델: `../docs/architecture/database.md` ([링크](https://github.com/avg27/docs/blob/main/architecture/database.md))
- API 초안: `../docs/contracts/openapi.yaml` ([링크](https://github.com/avg27/docs/blob/main/contracts/openapi.yaml))
- 규칙별 검사 위치: `../docs/verification/enforcement.md` ([링크](https://github.com/avg27/docs/blob/main/verification/enforcement.md))

## 이 저장소의 문서

코드를 고치기 전에 `docs/README.md`를 읽고 필요한 문서만 연다. 코드 위치와 구현 상태는 `docs/code-map.md`, 검사 방법은 `docs/checks.md`에 있다.
작업으로 내용이 달라지면 같은 PR에서 함께 고친다.

## 지킬 것

- Java 21을 쓴다. 버전을 바꾸지 않는다.
- 권한, 승인 기한, 배포 버전은 실행 직전에 백엔드에서 다시 확인한다.
- 같은 승인으로 롤백 명령을 두 번 보내지 않는다.
- 요구사항 내용은 여기에 옮겨 적지 않는다. 원본은 `docs` 저장소에만 둔다.
- 비밀값과 `.env`는 커밋하지 않는다.

## 확인 명령

```bash
./gradlew check   # 테스트에 Docker가 필요하다
```

실행한 검사와 결과를 보고하고, 실행하지 못한 검사는 이유를 적는다.
