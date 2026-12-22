package io.github.avg27.recovery.incident;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Grafana Alerting 웹훅 수신 지점 (POST /webhooks/grafana).
 *
 * TODO(1단계):
 *  - 웹훅 서명·타임스탬프 검증 (재전송 방지)
 *  - 경보 원본과 전송 대기 이벤트를 한 트랜잭션으로 저장 (아웃박스)
 *  - 환경·서비스·경보 식별자·발생 시각으로 중복 장애 구분
 */
@RestController
@RequestMapping("/webhooks/grafana")
class GrafanaWebhookController {

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    Map<String, String> receive(@RequestBody Map<String, Object> payload) {
        return Map.of("status", "accepted");
    }
}
