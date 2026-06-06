ALTER TABLE app.reorder_alerts
    ADD COLUMN IF NOT EXISTS recommended_order_qty BIGINT;
