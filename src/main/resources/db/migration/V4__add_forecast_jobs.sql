CREATE TABLE IF NOT EXISTS ai.forecast_jobs (
    job_id       VARCHAR(36)  PRIMARY KEY,
    status       VARCHAR(10)  NOT NULL DEFAULT 'running',
    product_id   INTEGER,
    warehouse_id INTEGER,
    result       TEXT,
    error        TEXT,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMPTZ
);
