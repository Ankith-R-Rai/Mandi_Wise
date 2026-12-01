-- =============================================================================
-- MandiWise: Flyway Migration V5
-- Description: Extend crop_rotation_rules for Multi-Factor Weather & Profit Recommendation
-- =============================================================================

ALTER TABLE crop_rotation_rules ADD COLUMN IF NOT EXISTS ideal_temp_min_c NUMERIC(5,2);
ALTER TABLE crop_rotation_rules ADD COLUMN IF NOT EXISTS ideal_temp_max_c NUMERIC(5,2);
ALTER TABLE crop_rotation_rules ADD COLUMN IF NOT EXISTS ideal_rain_14d_min_mm NUMERIC(6,2);
ALTER TABLE crop_rotation_rules ADD COLUMN IF NOT EXISTS ideal_rain_14d_max_mm NUMERIC(6,2);

ALTER TABLE crop_rotation_rules ADD COLUMN IF NOT EXISTS price_basis_type VARCHAR(40) NOT NULL DEFAULT 'MARKET_LINKED_ESTIMATE';
ALTER TABLE crop_rotation_rules ADD COLUMN IF NOT EXISTS tracked_commodity_name VARCHAR(80);
ALTER TABLE crop_rotation_rules ADD COLUMN IF NOT EXISTS reference_price_per_quintal NUMERIC(10,2);
ALTER TABLE crop_rotation_rules ADD COLUMN IF NOT EXISTS expected_yield_min_q_acre NUMERIC(8,2);
ALTER TABLE crop_rotation_rules ADD COLUMN IF NOT EXISTS expected_yield_max_q_acre NUMERIC(8,2);
ALTER TABLE crop_rotation_rules ADD COLUMN IF NOT EXISTS estimated_cost_per_acre NUMERIC(12,2);
ALTER TABLE crop_rotation_rules ADD COLUMN IF NOT EXISTS economic_source_label VARCHAR(200);
