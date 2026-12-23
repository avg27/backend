package io.github.avg27.recovery.incident;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
class IncidentRepository {

    private static final String SELECT = """
            SELECT i.id, i.environment, i.service, i.alert_name, i.status, i.started_at, i.alert_resolved_at,
                   (SELECT count(*) FROM alert_raw a WHERE a.incident_id = i.id) AS alert_count
            FROM incident i
            """;

    private final JdbcClient jdbc;

    IncidentRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** 같은 장애가 있으면 그 ID를, 없으면 새로 만들어 ID를 돌려줘요. 동시 요청은 고유 키가 막아요. */
    long findOrCreate(GrafanaWebhook.Alert alert) {
        return jdbc.sql("""
                        INSERT INTO incident (environment, service, alert_key, alert_name, started_at)
                        VALUES (:env, :service, :key, :name, :startedAt)
                        ON CONFLICT ON CONSTRAINT uq_incident_identity
                        DO UPDATE SET alert_name = excluded.alert_name
                        RETURNING id
                        """)
                .param("env", alert.label("env"))
                .param("service", alert.label("service"))
                .param("key", alert.key())
                .param("name", alert.label("alertname"))
                .param("startedAt", alert.startsAt())
                .query(Long.class)
                .single();
    }

    void markAlertResolved(long incidentId, OffsetDateTime resolvedAt) {
        jdbc.sql("UPDATE incident SET alert_resolved_at = :at WHERE id = :id AND alert_resolved_at IS NULL")
                .param("at", resolvedAt)
                .param("id", incidentId)
                .update();
    }

    long saveRaw(long incidentId, String payload) {
        return jdbc.sql("INSERT INTO alert_raw (incident_id, payload) VALUES (:id, :payload::jsonb) RETURNING id")
                .param("id", incidentId)
                .param("payload", payload)
                .query(Long.class)
                .single();
    }

    void addOutboxEvent(long alertRawId) {
        jdbc.sql("INSERT INTO outbox_event (alert_raw_id) VALUES (:id)").param("id", alertRawId).update();
    }

    List<Incident> findRecent(int limit) {
        return jdbc.sql(SELECT + " ORDER BY (i.alert_resolved_at IS NULL) DESC, i.started_at DESC, i.id DESC LIMIT :limit")
                .param("limit", limit)
                .query(Incident.class)
                .list();
    }

    Optional<Incident> findById(long id) {
        return jdbc.sql(SELECT + " WHERE i.id = :id").param("id", id).query(Incident.class).optional();
    }
}
