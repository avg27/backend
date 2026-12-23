package io.github.avg27.recovery.incident;

import java.time.OffsetDateTime;

public record Incident(
        long id,
        String environment,
        String service,
        String alertName,
        String status,
        OffsetDateTime startedAt,
        OffsetDateTime alertResolvedAt,
        long alertCount) {
}
