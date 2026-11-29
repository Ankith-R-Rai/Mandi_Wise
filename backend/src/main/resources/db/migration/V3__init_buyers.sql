-- =============================================================================
-- MandiWise: Flyway Migration V3
-- Description: Buyer Discovery & Highway Transit Corridor Module Schema
-- Tables: buyers, buyer_commodities
-- Best Practices: Supabase PostgreSQL Guidelines (UUIDs, TIMESTAMPTZ, Constraints, Indexes)
-- =============================================================================

-- 1. BUYERS TABLE
CREATE TABLE IF NOT EXISTS buyers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(180) NOT NULL,
    buyer_type VARCHAR(60) NOT NULL, -- RESTAURANT_DHABA, BULK_CATERER, COMMUNITY_COLLECTIVE, AGRO_PROCESSOR, WHOLESALER_APMC, RETAIL_CHAIN
    contact_person VARCHAR(150),
    phone_number VARCHAR(20),
    email VARCHAR(255),
    address TEXT,
    district VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL DEFAULT 'Karnataka',
    highway_corridor VARCHAR(50), -- NH-75, NH-48, NH-275, NH-44, NH-50
    waypoint_landmark VARCHAR(150), -- e.g. 'NH-75 Hoskote Highway Toll Plaza'
    latitude NUMERIC(10,7) CHECK (latitude IS NULL OR (latitude >= -90 AND latitude <= 90)),
    longitude NUMERIC(10,7) CHECK (longitude IS NULL OR (longitude >= -180 AND longitude <= 180)),
    verification_status VARCHAR(30) NOT NULL DEFAULT 'UNVERIFIED', -- VERIFIED, UNVERIFIED, PENDING_REVIEW
    verification_badge_reason TEXT,
    operating_hours VARCHAR(100) DEFAULT '06:00 AM - 09:00 PM',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. BUYER_COMMODITIES TABLE (With Win-Win Quoted Pricing)
CREATE TABLE IF NOT EXISTS buyer_commodities (
    buyer_id UUID NOT NULL REFERENCES buyers(id) ON DELETE CASCADE,
    commodity_id UUID NOT NULL REFERENCES commodities(id) ON DELETE CASCADE,
    buying_capacity_kg INT NOT NULL DEFAULT 1000,
    quoted_price_per_kg NUMERIC(10,2) NOT NULL,
    mandi_price_benchmark_per_kg NUMERIC(10,2),
    retail_market_price_per_kg NUMERIC(10,2),
    min_grade_accepted VARCHAR(20) NOT NULL DEFAULT 'Grade B',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_buyer_commodities PRIMARY KEY (buyer_id, commodity_id)
);

-- 3. INDEXES FOR HIGH-SPEED QUERIES
CREATE INDEX IF NOT EXISTS idx_buyers_district_status ON buyers(district, verification_status);
CREATE INDEX IF NOT EXISTS idx_buyers_corridor ON buyers(highway_corridor, is_active);
CREATE INDEX IF NOT EXISTS idx_buyers_type ON buyers(buyer_type);
CREATE INDEX IF NOT EXISTS idx_buyer_commodities_comm ON buyer_commodities(commodity_id);
