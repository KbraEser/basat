CREATE TABLE meter_limits (
    meter_id   UUID PRIMARY KEY,
    tenant_id  UUID           NOT NULL,
    max_kw     NUMERIC(12, 3) NOT NULL CHECK (max_kw > 0),
    updated_at TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE TABLE alerts (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id       UUID           NOT NULL,
    site_id         UUID           NOT NULL,
    site_name       VARCHAR(200)   NOT NULL,
    meter_id        UUID           NOT NULL,
    meter_name      VARCHAR(200)   NOT NULL,
    rule            VARCHAR(30)    NOT NULL CHECK (rule IN ('THRESHOLD')),
    status          VARCHAR(30)    NOT NULL CHECK (status IN ('OPEN', 'ACKNOWLEDGED', 'CLOSED')),
    power_kw        NUMERIC(12, 3) NOT NULL,
    limit_kw        NUMERIC(12, 3) NOT NULL,
    opened_at       TIMESTAMPTZ    NOT NULL,
    acknowledged_at TIMESTAMPTZ,
    closed_at       TIMESTAMPTZ
);

-- at most one alert that is not closed per meter and rule
CREATE UNIQUE INDEX uq_alerts_active ON alerts (meter_id, rule) WHERE status <> 'CLOSED';

CREATE INDEX idx_alerts_tenant_opened ON alerts (tenant_id, opened_at DESC);
