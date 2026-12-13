-- =============================================================================
-- MandiWise: Flyway Migration V6
-- Description: Farmer Activity Persistence Tables for Phase 11 Dashboard
-- Tables: recommendation_logs, quality_assessment_logs
-- =============================================================================

CREATE TABLE IF NOT EXISTS recommendation_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    commodity_name VARCHAR(120) NOT NULL,
    quantity_kg NUMERIC(12,2) NOT NULL CHECK (quantity_kg > 0),
    origin_district VARCHAR(100) NOT NULL,
    recommended_market_name VARCHAR(180) NOT NULL,
    recommended_market_district VARCHAR(100),
    modal_price_per_quintal NUMERIC(12,2) NOT NULL,
    estimated_net_earnings NUMERIC(14,2) NOT NULL,
    transport_cost NUMERIC(12,2) NOT NULL,
    vehicle_type VARCHAR(60),
    grade VARCHAR(60),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS quality_assessment_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    vegetable_type VARCHAR(80) NOT NULL,
    estimated_grade VARCHAR(80) NOT NULL,
    color_classification VARCHAR(120),
    confidence_score NUMERIC(5,2),
    defect_summary TEXT,
    image_filename VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_rec_logs_user_created ON recommendation_logs(user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_qa_logs_user_created ON quality_assessment_logs(user_id, created_at DESC);
