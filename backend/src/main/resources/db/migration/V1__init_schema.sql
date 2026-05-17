-- Users
CREATE TABLE users (
    id          UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,
    role        VARCHAR(50)  NOT NULL,
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Machines
CREATE TABLE machines (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    code            VARCHAR(50)  NOT NULL UNIQUE,
    name            VARCHAR(200) NOT NULL,
    production_line VARCHAR(100),
    location        VARCHAR(200),
    description     TEXT,
    status          VARCHAR(50)  NOT NULL DEFAULT 'IDLE',
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Metric readings (time-series)
CREATE TABLE metric_readings (
    id          UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    machine_id  UUID        NOT NULL REFERENCES machines(id),
    metric_type VARCHAR(50)  NOT NULL,
    value       DOUBLE PRECISION NOT NULL,
    unit        VARCHAR(20),
    recorded_at TIMESTAMP    NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_metric_machine_type_time ON metric_readings(machine_id, metric_type, recorded_at DESC);

-- Alert thresholds
CREATE TABLE alert_thresholds (
    id          UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    machine_id  UUID        NOT NULL REFERENCES machines(id),
    metric_type VARCHAR(50)  NOT NULL,
    min_value   DOUBLE PRECISION,
    max_value   DOUBLE PRECISION,
    severity    VARCHAR(20)  NOT NULL,
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    UNIQUE(machine_id, metric_type)
);

-- Alerts
CREATE TABLE alerts (
    id                UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    machine_id        UUID        NOT NULL REFERENCES machines(id),
    metric_type       VARCHAR(50)  NOT NULL,
    actual_value      DOUBLE PRECISION NOT NULL,
    threshold_value   DOUBLE PRECISION NOT NULL,
    severity          VARCHAR(20)  NOT NULL,
    message           TEXT,
    is_acknowledged   BOOLEAN      NOT NULL DEFAULT FALSE,
    acknowledged_by   UUID,
    acknowledged_at   TIMESTAMP,
    created_at        TIMESTAMP    NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_alerts_acknowledged ON alerts(is_acknowledged, created_at DESC);
CREATE INDEX idx_alerts_machine ON alerts(machine_id, created_at DESC);
