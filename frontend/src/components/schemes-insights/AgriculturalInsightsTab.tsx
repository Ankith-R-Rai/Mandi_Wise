import React, { useState, useEffect } from 'react';
import { Search, Sprout, Info, RotateCcw } from 'lucide-react';
import type {
  FarmContextState,
  InsightsOverviewResponse,
  SchemeFilterOptions,
} from '../../types/schemesInsights';
import { schemesInsightsService } from '../../services/schemesInsightsService';
import { CropRotationAdvisor } from './CropRotationAdvisor';
import { InsightCard } from './InsightCard';
import { Skeleton } from '../ui/Skeleton';
import { EmptyState } from '../ui/EmptyState';

interface AgriculturalInsightsTabProps {
  context: FarmContextState;
  filterOptions: SchemeFilterOptions;
}

const INSIGHT_CATEGORIES = [
  { value: '', label: 'All Topics' },
  { value: 'PEST_DISEASE', label: 'Pest & Disease IDM' },
  { value: 'POST_HARVEST', label: 'Post-Harvest & Curing' },
  { value: 'SOIL_HEALTH', label: 'Soil Health & Fertigation' },
  { value: 'MARKET_READINESS', label: 'Market Readiness (e-NAM)' },
];

export const AgriculturalInsightsTab: React.FC<AgriculturalInsightsTabProps> = ({
  context,
  filterOptions,
}) => {
  const [category, setCategory] = useState<string>('');
  const [reliabilityTier, setReliabilityTier] = useState<string>('');
  const [search, setSearch] = useState<string>('');

  const [overview, setOverview] = useState<InsightsOverviewResponse | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [retryTick, setRetryTick] = useState<number>(0);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);

    schemesInsightsService
      .getInsights({
        commodity: context.crop,
        category,
        district: context.district,
        soilType: context.soilType,
        season: context.season,
        reliabilityTier,
        search,
      })
      .then((res) => {
        if (!cancelled) {
          setOverview(res);
          setLoading(false);
        }
      })
      .catch((err: any) => {
        if (!cancelled) {
          setError(err.message || 'Unable to load agricultural insights.');
          setLoading(false);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [context.crop, context.district, context.soilType, context.season, category, reliabilityTier, search, retryTick]);

  const resetFilters = () => {
    setCategory('');
    setReliabilityTier('');
    setSearch('');
  };

  return (
    <div className="space-y-6">
      {/* Section 1: Interactive Crop Rotation Advisor */}
      <CropRotationAdvisor context={context} availableCrops={filterOptions.crops} />

      {/* Section 2: Curated Karnataka Agronomy & Market Insights */}
      <div className="space-y-4">
        <div className="bg-white border border-emerald-900/10 rounded-2xl p-4 sm:p-5 shadow-xs space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <h2 className="text-lg font-extrabold text-surface-darkCharcoal">
                Sourced Crop &amp; District Advisories
              </h2>
              <p className="text-xs text-surface-muted">
                Clear separation between Official Extension (ICAR / UAS Bengaluru) and General Educational advisories.
              </p>
            </div>
            {overview && (
              <span className="text-xs font-bold text-forest bg-forest-lightSage px-3 py-1 rounded-full border border-forest-sage">
                {overview.insights.length} Insights
              </span>
            )}
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-12 gap-3 pt-2 border-t border-emerald-900/10">
            <div className="sm:col-span-4">
              <select
                aria-label="Filter by Insight Category"
                value={category}
                onChange={(e) => setCategory(e.target.value)}
                className="w-full px-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest cursor-pointer"
              >
                {INSIGHT_CATEGORIES.map((c) => (
                  <option key={c.label} value={c.value}>
                    {c.label}
                  </option>
                ))}
              </select>
            </div>

            <div className="sm:col-span-3">
              <select
                aria-label="Filter by Source Tier"
                value={reliabilityTier}
                onChange={(e) => setReliabilityTier(e.target.value)}
                className="w-full px-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest cursor-pointer"
              >
                <option value="">All Source Tiers</option>
                <option value="OFFICIAL_EXTENSION">Official Extension Only</option>
                <option value="EDUCATIONAL_GENERAL">General Educational</option>
              </select>
            </div>

            <div className="sm:col-span-4 relative">
              <Search className="w-3.5 h-3.5 text-surface-muted absolute left-3 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                placeholder="Search bacterial wilt, thrips, late blight, curing..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                className="w-full pl-9 pr-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest"
              />
            </div>

            <div className="sm:col-span-1 flex justify-end">
              <button
                type="button"
                onClick={resetFilters}
                title="Reset Insight Filters"
                className="w-full sm:w-auto px-3 py-2 rounded-xl border border-emerald-900/10 hover:bg-[#F8FAF7] text-surface-muted flex items-center justify-center cursor-pointer"
              >
                <RotateCcw className="w-4 h-4" />
              </button>
            </div>
          </div>

          {overview && overview.missingContextNotices.length > 0 && (
            <div className="flex items-start gap-2 text-[11px] text-surface-muted bg-[#F8FAF7] border border-emerald-900/10 p-2.5 rounded-xl">
              <Info className="w-3.5 h-3.5 text-forest shrink-0 mt-0.5" />
              <span>{overview.missingContextNotices.join(' ')}</span>
            </div>
          )}
        </div>

        {/* Insights Grid */}
        {loading ? (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
            {[1, 2, 3].map((n) => (
              <div key={n} className="bg-white border border-emerald-900/10 rounded-2xl p-5 space-y-3">
                <Skeleton className="h-5 w-1/2" />
                <Skeleton className="h-6 w-4/5" />
                <Skeleton variant="card" className="h-24" />
              </div>
            ))}
          </div>
        ) : error ? (
          <EmptyState
            icon={<Sprout className="w-6 h-6 text-semantic-error" />}
            title="Unable to Load Agricultural Insights"
            description={error}
            action={
              <button
                type="button"
                onClick={() => setRetryTick((t) => t + 1)}
                className="bg-forest text-white text-xs font-bold px-4 py-2 rounded-xl cursor-pointer"
              >
                Retry
              </button>
            }
          />
        ) : overview && overview.insights.length > 0 ? (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
            {overview.insights.map((insight) => (
              <InsightCard key={insight.id} insight={insight} />
            ))}
          </div>
        ) : (
          <EmptyState
            icon={<Sprout className="w-6 h-6" />}
            title="No Matching Agricultural Insights"
            description="Try selecting All Crops or clearing soil/season filters above to see Karnataka-wide guidance."
            action={
              <button
                type="button"
                onClick={resetFilters}
                className="bg-forest hover:bg-forest-deep text-white text-xs font-bold px-4 py-2 rounded-xl cursor-pointer"
              >
                Reset Insight Filters
              </button>
            }
          />
        )}

        {/* Source Attribution Disclaimer */}
        {overview && (
          <div className="flex items-start gap-2.5 p-4 rounded-2xl bg-[#F8FAF7] border border-emerald-900/10 text-xs text-surface-muted">
            <Info className="w-4 h-4 text-forest shrink-0 mt-0.5" />
            <span>{overview.advisoryDisclaimer}</span>
          </div>
        )}
      </div>
    </div>
  );
};
