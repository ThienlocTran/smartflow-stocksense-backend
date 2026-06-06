-- =============================================================
-- StockSense — Full Schema Bootstrap
-- Consolidates all structural migrations into one clean file.
-- =============================================================

-- SCHEMAS
CREATE SCHEMA IF NOT EXISTS app;
CREATE SCHEMA IF NOT EXISTS ai;

-- USERS
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'app_user') THEN
        CREATE USER app_user WITH PASSWORD 'app_pass';
    END IF;
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'ai_user') THEN
        CREATE USER ai_user WITH PASSWORD 'ai_pass';
    END IF;
END
$$;

GRANT USAGE, CREATE ON SCHEMA app TO app_user;
GRANT USAGE         ON SCHEMA app TO ai_user;
GRANT USAGE, CREATE ON SCHEMA ai  TO ai_user;
GRANT USAGE         ON SCHEMA ai  TO app_user;

-- =============================================================
-- APP SCHEMA
-- =============================================================

CREATE TABLE app.users (
    id            BIGSERIAL    PRIMARY KEY,
    username      VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_users_username ON app.users (username);

CREATE TABLE app.warehouses (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    location    VARCHAR(255),
    capacity    BIGINT,
    description TEXT,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE app.products (
    id                  BIGSERIAL    PRIMARY KEY,
    sku                 VARCHAR(100) NOT NULL UNIQUE,
    name                VARCHAR(255) NOT NULL,
    unit                VARCHAR(50),
    category            VARCHAR(100),
    min_stock_threshold BIGINT       NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_products_sku      ON app.products (sku);
CREATE INDEX idx_products_category ON app.products (category);

CREATE TABLE app.inventory (
    id           BIGSERIAL   PRIMARY KEY,
    product_id   BIGINT      NOT NULL REFERENCES app.products(id),
    warehouse_id BIGINT      NOT NULL REFERENCES app.warehouses(id),
    quantity     BIGINT      NOT NULL DEFAULT 0,
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (product_id, warehouse_id)
);
CREATE INDEX idx_inventory_product_id   ON app.inventory (product_id);
CREATE INDEX idx_inventory_warehouse_id ON app.inventory (warehouse_id);

CREATE TABLE app.inventory_transactions (
    id               BIGSERIAL   PRIMARY KEY,
    product_id       BIGINT      NOT NULL REFERENCES app.products(id),
    warehouse_id     BIGINT      NOT NULL REFERENCES app.warehouses(id),
    transaction_type VARCHAR(3)  NOT NULL CHECK (transaction_type IN ('IN', 'OUT')),
    quantity         BIGINT      NOT NULL CHECK (quantity > 0),
    note             TEXT,
    created_by       BIGINT      REFERENCES app.users(id),
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_inv_txn_product_id   ON app.inventory_transactions (product_id);
CREATE INDEX idx_inv_txn_warehouse_id ON app.inventory_transactions (warehouse_id);
CREATE INDEX idx_inv_txn_created_at   ON app.inventory_transactions (created_at);
CREATE INDEX idx_inv_txn_type_date    ON app.inventory_transactions (transaction_type, created_at);

CREATE TABLE app.reorder_alerts (
    id               BIGSERIAL    PRIMARY KEY,
    product_id       BIGINT       NOT NULL REFERENCES app.products(id),
    warehouse_id     BIGINT       NOT NULL REFERENCES app.warehouses(id),
    alert_date       DATE         NOT NULL,
    forecasted_stock NUMERIC(12,2),
    threshold        BIGINT       NOT NULL,
    status           VARCHAR(10)  NOT NULL CHECK (status IN ('OPEN', 'RESOLVED')),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_reorder_product_id   ON app.reorder_alerts (product_id);
CREATE INDEX idx_reorder_warehouse_id ON app.reorder_alerts (warehouse_id);
CREATE INDEX idx_reorder_status       ON app.reorder_alerts (status);

-- =============================================================
-- AI SCHEMA
-- =============================================================

CREATE TABLE ai.sku_clusters (
    id                BIGSERIAL   PRIMARY KEY,
    product_id        BIGINT      NOT NULL REFERENCES app.products(id),
    cluster_id        INT         NOT NULL,
    volatility_score  NUMERIC(6,4),
    trend_score       NUMERIC(6,4),
    seasonality_score NUMERIC(6,4),
    best_model        VARCHAR(50),
    assigned_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_sku_clusters_product_id ON ai.sku_clusters (product_id);

CREATE TABLE ai.model_metadata (
    id           BIGSERIAL   PRIMARY KEY,
    product_id   BIGINT      NOT NULL REFERENCES app.products(id),
    warehouse_id BIGINT      NOT NULL REFERENCES app.warehouses(id),
    model_type   VARCHAR(20) NOT NULL,
    smape        NUMERIC(7,4),
    version      INT         NOT NULL DEFAULT 1,
    is_winner    BOOLEAN     NOT NULL DEFAULT FALSE,
    trained_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_model_meta_product_id   ON ai.model_metadata (product_id);
CREATE INDEX idx_model_meta_warehouse_id ON ai.model_metadata (warehouse_id);
CREATE INDEX idx_model_meta_is_winner    ON ai.model_metadata (is_winner);
CREATE INDEX idx_model_meta_trained_at   ON ai.model_metadata (trained_at);

CREATE TABLE ai.forecast_results (
    id                 BIGSERIAL   PRIMARY KEY,
    product_id         BIGINT      NOT NULL REFERENCES app.products(id),
    warehouse_id       BIGINT      NOT NULL REFERENCES app.warehouses(id),
    forecast_date      DATE        NOT NULL,
    horizon_days       INT         NOT NULL CHECK (horizon_days IN (7, 14, 30)),
    predicted_quantity BIGINT,
    model_type         VARCHAR(20) NOT NULL,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_forecast_product_id   ON ai.forecast_results (product_id);
CREATE INDEX idx_forecast_warehouse_id ON ai.forecast_results (warehouse_id);
CREATE INDEX idx_forecast_horizon      ON ai.forecast_results (horizon_days);
CREATE INDEX idx_forecast_product_wh   ON ai.forecast_results (product_id, warehouse_id, forecast_date);

CREATE TABLE ai.drift_log (
    id                BIGSERIAL   PRIMARY KEY,
    product_id        BIGINT      NOT NULL REFERENCES app.products(id),
    warehouse_id      BIGINT      NOT NULL REFERENCES app.warehouses(id),
    detected_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    rolling_smape     NUMERIC(7,4),
    threshold_smape   NUMERIC(7,4),
    retrain_triggered BOOLEAN     NOT NULL DEFAULT FALSE
);
CREATE INDEX idx_drift_product_id  ON ai.drift_log (product_id);
CREATE INDEX idx_drift_detected_at ON ai.drift_log (detected_at);

-- =============================================================
-- GRANTS
-- =============================================================

-- app_user: full access to app schema, read-only on ai schema
GRANT ALL     ON ALL TABLES    IN SCHEMA app TO app_user;
GRANT ALL     ON ALL SEQUENCES IN SCHEMA app TO app_user;
GRANT SELECT  ON ALL TABLES    IN SCHEMA ai  TO app_user;
GRANT USAGE   ON ALL SEQUENCES IN SCHEMA ai  TO app_user;

-- ai_user: read-only on app schema, full access on ai schema
-- Plus write access to reorder_alerts (for alert generation)
GRANT SELECT         ON ALL TABLES    IN SCHEMA app TO ai_user;
GRANT INSERT, UPDATE ON app.reorder_alerts           TO ai_user;
GRANT ALL            ON ALL TABLES    IN SCHEMA ai  TO ai_user;
GRANT ALL            ON ALL SEQUENCES IN SCHEMA ai  TO ai_user;

-- Default privileges for tables created later
ALTER DEFAULT PRIVILEGES IN SCHEMA app GRANT ALL    ON TABLES    TO app_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA app GRANT ALL    ON SEQUENCES TO app_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA app GRANT SELECT ON TABLES    TO ai_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA ai  GRANT SELECT ON TABLES    TO app_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA ai  GRANT ALL    ON TABLES    TO ai_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA ai  GRANT ALL    ON SEQUENCES TO ai_user;
