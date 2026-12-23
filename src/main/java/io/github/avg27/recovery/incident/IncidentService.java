package io.github.avg27.recovery.incident;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

@Service
class IncidentService {

    private final IncidentRepository incidents;
    private final JsonMapper json;

    IncidentService(IncidentRepository incidents, JsonMapper json) {
        this.incidents = incidents;
        this.json = json;
    }

    /** 경보별로 나눠 원본과 전송 대기 기록을 한 트랜잭션으로 저장해요. (FR-EVT-01, FR-EVT-02) */
    @Transactional
    List<Long> receive(GrafanaWebhook webhook) {
        return webhook.alerts().stream().map(this::receive).distinct().toList();
    }

    private long receive(GrafanaWebhook.Alert alert) {
        long incidentId = incidents.findOrCreate(alert);
        incidents.addOutboxEvent(incidents.saveRaw(incidentId, json.writeValueAsString(alert)));
        if (alert.resolved()) {
            // 시작 시각까지 같은 장애에만 적용돼요. 서비스 정상화 판정은 별도예요. (FR-EVT-07, FR-RCV-06)
            incidents.markAlertResolved(incidentId, Objects.requireNonNullElseGet(alert.endsAt(), OffsetDateTime::now));
        }
        return incidentId;
    }
}
