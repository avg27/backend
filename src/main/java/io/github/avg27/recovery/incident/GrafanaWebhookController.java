package io.github.avg27.recovery.incident;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/** Grafana Alerting 웹훅 수신 (FR-EVT-01, NFR-SEC-04). */
@RestController
@RequestMapping("/webhooks/grafana")
class GrafanaWebhookController {

    private final IncidentService incidents;
    private final String token;

    GrafanaWebhookController(IncidentService incidents, @Value("${recovery.webhook.token}") String token) {
        this.incidents = incidents;
        this.token = token;
    }

    record Accepted(List<Long> incidentIds) {
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    Accepted receive(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @Valid @RequestBody GrafanaWebhook webhook) {
        if (!authorized(authorization)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return new Accepted(incidents.receive(webhook));
    }

    private boolean authorized(String authorization) {
        return !token.isBlank() && authorization != null && MessageDigest.isEqual(
                ("Bearer " + token).getBytes(StandardCharsets.UTF_8),
                authorization.getBytes(StandardCharsets.UTF_8));
    }
}
