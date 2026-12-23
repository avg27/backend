-- FR-EVT-03: 환경, 서비스, 경보 식별자, 발생 시각이 같으면 같은 장애
CREATE TABLE incident (
    id                bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    environment       text        NOT NULL,
    service           text        NOT NULL,
    alert_key         text        NOT NULL,
    alert_name        text        NOT NULL,
    started_at        timestamptz NOT NULL,
    status            text        NOT NULL DEFAULT 'DETECTED',
    alert_resolved_at timestamptz,
    created_at        timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_incident_identity UNIQUE (environment, service, alert_key, started_at)
);

-- 받은 경보 원본. 중복 경보도 모두 남겨요.
CREATE TABLE alert_raw (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    incident_id bigint      NOT NULL REFERENCES incident (id),
    payload     jsonb       NOT NULL,
    received_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX ix_alert_raw_incident ON alert_raw (incident_id);

-- FR-EVT-02: 전송 대기 기록. published_at이 비어 있으면 아직 발행 전이에요.
CREATE TABLE outbox_event (
    id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    alert_raw_id bigint      NOT NULL REFERENCES alert_raw (id),
    created_at   timestamptz NOT NULL DEFAULT now(),
    published_at timestamptz
);
CREATE INDEX ix_outbox_unpublished ON outbox_event (id) WHERE published_at IS NULL;
