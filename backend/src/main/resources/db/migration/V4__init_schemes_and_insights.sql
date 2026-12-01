-- =============================================================================
-- MandiWise: Flyway Migration V4
-- Description: Government Schemes & Agricultural Insights Schema
-- Tables: government_schemes, agricultural_insights, insight_commodities, crop_rotation_rules
-- Best Practices: Supabase PostgreSQL Guidelines (UUIDs, TIMESTAMPTZ, Constraints, Indexes)
-- =============================================================================

-- 1. GOVERNMENT_SCHEMES TABLE
CREATE TABLE IF NOT EXISTS government_schemes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug VARCHAR(120) UNIQUE NOT NULL,
    name VARCHAR(220) NOT NULL,
    short_summary TEXT NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(60) NOT NULL,
    administering_department VARCHAR(180) NOT NULL,
    level VARCHAR(30) NOT NULL CHECK (level IN ('CENTRAL', 'STATE', 'DISTRICT', 'OTHER')),
    state VARCHAR(100) DEFAULT 'Karnataka',
    eligibility_summary TEXT NOT NULL,
    additional_conditions_text TEXT,
    benefits_summary TEXT NOT NULL,
    required_documents TEXT NOT NULL,
    application_steps TEXT NOT NULL,
    application_url TEXT,
    max_land_area_acres NUMERIC(10,2),
    min_land_area_acres NUMERIC(10,2),
    eligible_farmer_categories VARCHAR(255) NOT NULL DEFAULT 'ALL',
    eligible_irrigation_types VARCHAR(255) NOT NULL DEFAULT 'ALL',
    applicable_seasons VARCHAR(120) NOT NULL DEFAULT 'ALL',
    target_districts TEXT NOT NULL DEFAULT 'ALL',
    target_crops TEXT NOT NULL DEFAULT 'ALL',
    source_id UUID REFERENCES data_sources(id) ON DELETE SET NULL,
    official_source_label VARCHAR(180) NOT NULL,
    last_verified_at TIMESTAMPTZ NOT NULL,
    deadline_text VARCHAR(120),
    scheme_status VARCHAR(30) NOT NULL CHECK (scheme_status IN ('ACTIVE', 'INACTIVE', 'UNDER_REVIEW', 'UNKNOWN')),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. AGRICULTURAL_INSIGHTS TABLE
CREATE TABLE IF NOT EXISTS agricultural_insights (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug VARCHAR(120) UNIQUE NOT NULL,
    title VARCHAR(220) NOT NULL,
    category VARCHAR(60) NOT NULL,
    summary TEXT NOT NULL,
    content TEXT NOT NULL,
    district VARCHAR(100),
    applicable_soil_types VARCHAR(255) NOT NULL DEFAULT 'ALL',
    applicable_seasons VARCHAR(120) NOT NULL DEFAULT 'ALL',
    source_id UUID REFERENCES data_sources(id) ON DELETE SET NULL,
    source_label VARCHAR(180) NOT NULL,
    reliability_tier VARCHAR(40) NOT NULL CHECK (reliability_tier IN ('OFFICIAL_EXTENSION', 'EDUCATIONAL_GENERAL', 'UNVERIFIED')),
    last_verified_at TIMESTAMPTZ NOT NULL,
    publication_status VARCHAR(30) NOT NULL CHECK (publication_status IN ('PUBLISHED', 'UNDER_REVIEW', 'OUTDATED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. INSIGHT_COMMODITIES JOIN TABLE (Supports tracked & non-APMC crops cleanly)
CREATE TABLE IF NOT EXISTS insight_commodities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    insight_id UUID NOT NULL REFERENCES agricultural_insights(id) ON DELETE CASCADE,
    commodity_id UUID REFERENCES commodities(id) ON DELETE SET NULL,
    commodity_normalized_name VARCHAR(120) NOT NULL,
    commodity_display_name VARCHAR(120) NOT NULL,
    CONSTRAINT uk_insight_commodity_name UNIQUE (insight_id, commodity_normalized_name)
);

-- 4. CROP_ROTATION_RULES TABLE
CREATE TABLE IF NOT EXISTS crop_rotation_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug VARCHAR(120) UNIQUE NOT NULL,
    previous_crop_normalized VARCHAR(120) NOT NULL,
    previous_crop_family VARCHAR(80) NOT NULL,
    recommended_next_crop VARCHAR(120) NOT NULL,
    recommended_family VARCHAR(80) NOT NULL,
    suitable_soil_types VARCHAR(255) NOT NULL DEFAULT 'ALL',
    suitable_seasons VARCHAR(120) NOT NULL DEFAULT 'ALL',
    suitable_irrigation_types VARCHAR(255) NOT NULL DEFAULT 'ALL',
    priority_rank INT NOT NULL DEFAULT 1,
    agronomic_rationale TEXT NOT NULL,
    soil_benefit_summary TEXT NOT NULL,
    cautions_and_limitations TEXT NOT NULL,
    source_label VARCHAR(180) NOT NULL,
    last_verified_at TIMESTAMPTZ NOT NULL
);

-- 5. INDEXES (Supabase Best Practices: FK Coverage & Filtering Performance)
CREATE INDEX IF NOT EXISTS idx_schemes_level_status ON government_schemes(level, scheme_status);
CREATE INDEX IF NOT EXISTS idx_schemes_category ON government_schemes(category);
CREATE INDEX IF NOT EXISTS idx_schemes_source_id ON government_schemes(source_id);

CREATE INDEX IF NOT EXISTS idx_insights_category_status ON agricultural_insights(category, publication_status);
CREATE INDEX IF NOT EXISTS idx_insights_district ON agricultural_insights(district);
CREATE INDEX IF NOT EXISTS idx_insights_source_id ON agricultural_insights(source_id);

CREATE INDEX IF NOT EXISTS idx_insight_commodities_insight ON insight_commodities(insight_id);
CREATE INDEX IF NOT EXISTS idx_insight_commodities_norm ON insight_commodities(commodity_normalized_name);
CREATE INDEX IF NOT EXISTS idx_insight_commodities_comm ON insight_commodities(commodity_id);

CREATE INDEX IF NOT EXISTS idx_rotation_prev_crop ON crop_rotation_rules(previous_crop_normalized);
