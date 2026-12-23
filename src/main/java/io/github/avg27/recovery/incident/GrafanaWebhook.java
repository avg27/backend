package io.github.avg27.recovery.incident;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/** Grafana Alerting 웹훅 본문 중 우리가 쓰는 필드. */
record GrafanaWebhook(@NotNull List<@Valid @NotNull Alert> alerts) {

    record Alert(
            @NotNull String status,
            Map<String, String> labels,
            Map<String, String> annotations,
            @NotNull OffsetDateTime startsAt,
            OffsetDateTime endsAt,
            String fingerprint) {

        /** 라벨이 빠져도 경보를 버리지 않고 unknown으로 저장해요. */
        String label(String name) {
            return labels == null ? "unknown" : labels.getOrDefault(name, "unknown");
        }

        String key() {
            return fingerprint == null || fingerprint.isBlank() ? label("alertname") : fingerprint;
        }

        boolean resolved() {
            return "resolved".equals(status);
        }
    }
}
