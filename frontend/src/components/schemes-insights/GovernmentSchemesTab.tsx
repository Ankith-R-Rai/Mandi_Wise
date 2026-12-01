import React, { useState, useEffect } from 'react';
import { Search, Filter, Landmark, ShieldAlert, RotateCcw } from 'lucide-react';
import type { FarmContextState, SchemeFilterOptions, SchemeSummary } from '../../types/schemesInsights';
import { schemesInsightsService } from '../../services/schemesInsightsService';
import { SchemeCard } from './SchemeCard';
import { SchemeDetailModal } from './SchemeDetailModal';
import { Skeleton } from '../ui/Skeleton';
import { EmptyState } from '../ui/EmptyState';
import { cn } from '../../utils/cn';

interface GovernmentSchemesTabProps {
  context: FarmContextState;
  filterOptions: SchemeFilterOptions;
}

const CATEGORY_LABELS: Record<string, string> = {
  INCOME_SUPPORT: 'Income Support',
  CROP_INSURANCE: 'Crop Insurance',
  IRRIGATION: 'Irrigation & Solar',
  SOIL_HEALTH: 'Soil Health',
  CREDIT: 'Credit & Interest Subvention',
  HORTICULTURE: 'Horticulture & Storage',
  MARKET_LINKAGE: 'Market Linkage',
};

export const GovernmentSchemesTab: React.FC<GovernmentSchemesTabProps> = ({
  context,
  filterOptions,
}) => {
  const [level, setLevel] = useState<string>('');
  const [category, setCategory] = useState<string>('');
  const [potentiallyEligibleOnly, setPotentiallyEligibleOnly] = useState<boolean>(false);
  const [includeOutdated, setIncludeOutdated] = useState<boolean>(true);
  const [search, setSearch] = useState<string>('');

  const [schemes, setSchemes] = useState<SchemeSummary[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [selectedSchemeId, setSelectedSchemeId] = useState<string | null>(null);
  const [retryTick, setRetryTick] = useState<number>(0);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);

    schemesInsightsService
      .getSchemes({
        level,
        category,
        search,
        includeOutdated,
        potentiallyEligibleOnly,
        context,
      })
      .then((res) => {
        if (!cancelled) {
          setSchemes(res);
          setLoading(false);
        }
      })
      .catch((err: any) => {
        if (!cancelled) {
          setError(err.message || 'Unable to fetch government schemes from server.');
          setLoading(false);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [level, category, search, includeOutdated, potentiallyEligibleOnly, context, retryTick]);

  const resetLocalFilters = () => {
    setLevel('');
    setCategory('');
    setPotentiallyEligibleOnly(false);
    setIncludeOutdated(true);
    setSearch('');
  };

  return (
    <div className="space-y-5">
      {/* Persistent Potential Eligibility Advisory */}
      <div className="flex items-start gap-3 p-4 rounded-2xl bg-white border border-emerald-900/10 text-xs text-surface-charcoal shadow-xs">
        <ShieldAlert className="w-4 h-4 text-forest shrink-0 mt-0.5" />
        <p>
          <strong>Indication Only — Not Official Approval:</strong> MandiWise compares your selected farm context against published scheme norms to show{' '}
          <strong>Potential Eligibility</strong>. Final verification of RTC land records, FRUITS ID, and benefit sanction rests with the administering government department.
        </p>
      </div>

      {/* Filter Bar */}
      <div className="bg-white border border-emerald-900/10 rounded-2xl p-4 sm:p-5 shadow-xs space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-3">
          {/* Level Chips */}
          <div className="flex flex-wrap items-center gap-2">
            <span className="text-[11px] font-bold uppercase tracking-wider text-surface-muted flex items-center gap-1 mr-1">
              <Filter className="w-3.5 h-3.5" />
              Level:
            </span>
            {[
              { value: '', label: 'All Levels' },
              { value: 'CENTRAL', label: 'Central Govt' },
              { value: 'STATE', label: 'Karnataka State' },
            ].map((item) => (
              <button
                key={item.label}
                type="button"
                onClick={() => setLevel(item.value)}
                className={cn(
                  'px-3 py-1.5 rounded-full text-xs font-bold border transition-colors cursor-pointer',
                  level === item.value
                    ? 'bg-forest text-white border-forest'
                    : 'bg-[#F8FAF7] text-surface-charcoal border-emerald-900/10 hover:border-forest/40'
                )}
              >
                {item.label}
              </button>
            ))}
          </div>

          {/* Toggles */}
          <div className="flex flex-wrap items-center gap-2">
            <button
              type="button"
              onClick={() => setPotentiallyEligibleOnly(!potentiallyEligibleOnly)}
              className={cn(
                'px-3 py-1.5 rounded-xl text-xs font-bold border transition-all cursor-pointer',
                potentiallyEligibleOnly
                  ? 'bg-forest-lightSage text-forest border-forest'
                  : 'bg-[#F8FAF7] text-surface-charcoal border-emerald-900/10 hover:border-forest/40'
              )}
            >
              Potentially Eligible Only
            </button>

            <button
              type="button"
              onClick={() => setIncludeOutdated(!includeOutdated)}
              className={cn(
                'px-3 py-1.5 rounded-xl text-xs font-semibold border transition-all cursor-pointer',
                !includeOutdated
                  ? 'bg-amber-50 text-amber-800 border-amber-300'
                  : 'bg-[#F8FAF7] text-surface-muted border-emerald-900/10'
              )}
            >
              {includeOutdated ? 'Showing All Records' : 'Hiding Outdated / Review'}
            </button>
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-12 gap-3 pt-2 border-t border-emerald-900/10">
          <div className="sm:col-span-5">
            <select
              aria-label="Filter by Scheme Category"
              value={category}
              onChange={(e) => setCategory(e.target.value)}
              className="w-full px-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest cursor-pointer"
            >
              <option value="">All Scheme Categories</option>
              {filterOptions.categories.map((cat) => (
                <option key={cat} value={cat}>
                  {CATEGORY_LABELS[cat] || cat}
                </option>
              ))}
            </select>
          </div>

          <div className="sm:col-span-6 relative">
            <Search className="w-3.5 h-3.5 text-surface-muted absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              placeholder="Search PM-KISAN, Krishi Bhagya, drip irrigation, insurance..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="w-full pl-9 pr-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest"
            />
          </div>

          <div className="sm:col-span-1 flex justify-end">
            <button
              type="button"
              onClick={resetLocalFilters}
              title="Reset Scheme Filters"
              className="w-full sm:w-auto px-3 py-2 rounded-xl border border-emerald-900/10 hover:bg-[#F8FAF7] text-surface-muted flex items-center justify-center cursor-pointer"
            >
              <RotateCcw className="w-4 h-4" />
            </button>
          </div>
        </div>
      </div>

      {/* Results Area */}
      {loading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
          {[1, 2, 3].map((n) => (
            <div key={n} className="bg-white border border-emerald-900/10 rounded-2xl p-5 space-y-3">
              <Skeleton className="h-5 w-1/2" />
              <Skeleton className="h-6 w-4/5" />
              <Skeleton variant="card" className="h-24" />
              <Skeleton className="h-10 w-full" />
            </div>
          ))}
        </div>
      ) : error ? (
        <EmptyState
          icon={<Landmark className="w-6 h-6 text-semantic-error" />}
          title="Unable to Load Schemes"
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
      ) : schemes.length === 0 ? (
        <EmptyState
          icon={<Landmark className="w-6 h-6" />}
          title="No Matching Schemes Found"
          description="Try clearing your search or turning off 'Potentially Eligible Only' while filling in your district and land area above."
          action={
            <button
              type="button"
              onClick={resetLocalFilters}
              className="bg-forest hover:bg-forest-deep text-white text-xs font-bold px-4 py-2 rounded-xl cursor-pointer"
            >
              Reset Scheme Filters
            </button>
          }
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
          {schemes.map((scheme) => (
            <SchemeCard
              key={scheme.id}
              scheme={scheme}
              onViewDetails={(id) => setSelectedSchemeId(id)}
            />
          ))}
        </div>
      )}

      {/* Scheme Detail Modal */}
      <SchemeDetailModal
        schemeId={selectedSchemeId}
        context={context}
        onClose={() => setSelectedSchemeId(null)}
      />
    </div>
  );
};
