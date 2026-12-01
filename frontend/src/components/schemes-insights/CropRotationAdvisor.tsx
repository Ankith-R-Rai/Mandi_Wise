import React, { useState, useEffect, useMemo } from 'react';
import {
  RefreshCw,
  AlertTriangle,
  Sprout,
  ShieldAlert,
  CheckCircle2,
  BookOpen,
  ArrowRight,
  CloudRain,
  Thermometer,
  TrendingUp,
  ExternalLink,
  SlidersHorizontal,
} from 'lucide-react';
import type { CropRotationResponse, FarmContextState, RotationSortBy } from '../../types/schemesInsights';
import { schemesInsightsService } from '../../services/schemesInsightsService';
import { CommodityIcon } from '../ui/CommodityIcon';
import { Badge } from '../ui/Badge';
import { Skeleton } from '../ui/Skeleton';
import { cn } from '../../utils/cn';

interface CropRotationAdvisorProps {
  context: FarmContextState;
  availableCrops: string[];
}

const SORT_OPTIONS: { value: RotationSortBy; label: string }[] = [
  { value: 'COMPOSITE', label: 'Best Overall' },
  { value: 'PROFIT', label: 'Highest Profit' },
  { value: 'WEATHER_AND_FARM', label: 'Weather & Farm Fit' },
];

const formatInr = (val: number) =>
  new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0,
  }).format(val);

export const CropRotationAdvisor: React.FC<CropRotationAdvisorProps> = ({
  context,
  availableCrops,
}) => {
  const [selectedPrevCrop, setSelectedPrevCrop] = useState<string>(context.crop || 'Tomato');
  const [sortBy, setSortBy] = useState<RotationSortBy>('COMPOSITE');
  const [data, setData] = useState<CropRotationResponse | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const rotationCrops = useMemo(() => {
    const merged = [...availableCrops, 'Ragi', 'Maize'];
    const seen = new Set<string>();
    return merged.filter((crop) => {
      const key = crop.toLowerCase();
      if (seen.has(key)) return false;
      seen.add(key);
      return true;
    });
  }, [availableCrops]);

  useEffect(() => {
    if (context.crop) {
      setSelectedPrevCrop(context.crop);
    }
  }, [context.crop]);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);

    schemesInsightsService
      .getCropRotation({
        previousCrop: selectedPrevCrop,
        district: context.district,
        soilType: context.soilType,
        irrigationType: context.irrigationType,
        season: context.season,
        landAreaAcres: context.landAreaAcres,
        sortBy,
      })
      .then((res) => {
        if (!cancelled) {
          setData(res);
          setLoading(false);
        }
      })
      .catch((err: any) => {
        if (!cancelled) {
          setError(err.message || 'Unable to load next-crop recommendations.');
          setLoading(false);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [
    selectedPrevCrop,
    context.district,
    context.soilType,
    context.irrigationType,
    context.season,
    context.landAreaAcres,
    sortBy,
  ]);

  const weather = data?.weatherSnapshot;

  return (
    <div className="bg-white border border-emerald-900/10 rounded-3xl p-5 sm:p-6 shadow-sm space-y-5">
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-4 pb-4 border-b border-emerald-900/10">
        <div className="flex items-start gap-3">
          <div className="p-2.5 rounded-2xl bg-forest-lightSage text-forest border border-forest-sage">
            <RefreshCw className="w-5 h-5" />
          </div>
          <div>
            <span className="text-[11px] font-bold uppercase tracking-wider text-forest block">
              Multi-Factor Next Crop Engine
            </span>
            <h2 className="text-lg sm:text-xl font-extrabold text-surface-darkCharcoal">
              Next Crop &amp; Profit Advisor
            </h2>
            <p className="text-xs text-surface-muted mt-0.5">
              Ranks follow-up crops by agronomic rotation fit, live 14-day district weather, and verified GoI MSP / AGMARKNET net returns per acre.
            </p>
          </div>
        </div>

        {data?.previousCropFamily && (
          <div className="px-3.5 py-2 rounded-2xl bg-[#F8FAF7] border border-emerald-900/10 text-xs">
            <span className="text-surface-muted block text-[10px] font-bold uppercase tracking-wider">
              Previous Host Family
            </span>
            <span className="font-bold text-surface-darkCharcoal flex items-center gap-1.5 mt-0.5">
              <CommodityIcon commodity={data.previousCrop} size={15} />
              {data.previousCrop} ({data.previousCropFamily})
            </span>
          </div>
        )}
      </div>

      {/* 14-Day Weather Outlook Strip */}
      {weather && (
        <div className="p-3.5 rounded-2xl bg-[#EDF5F0] border border-forest-sage/60 flex flex-wrap items-center justify-between gap-3 text-xs">
          <div className="flex flex-wrap items-center gap-4">
            <div className="flex items-center gap-2 font-bold text-surface-darkCharcoal">
              <CloudRain className="w-4 h-4 text-forest shrink-0" />
              <span>{weather.district}</span>
              <Badge variant={weather.liveForecast ? 'fresh' : 'acceptable'} size="sm">
                {weather.liveForecast ? 'Live 14-Day Forecast' : 'IMD Seasonal Normal'}
              </Badge>
            </div>
            <span className="inline-flex items-center gap-1 text-surface-charcoal font-medium">
              <Thermometer className="w-3.5 h-3.5 text-forest" />
              {weather.avgTempMinC}°C – {weather.avgTempMaxC}°C
            </span>
            <span className="inline-flex items-center gap-1 text-surface-charcoal font-medium">
              <CloudRain className="w-3.5 h-3.5 text-forest" />
              {weather.totalRain14dMm} mm rain ({weather.rainyDaysCount} rainy days)
            </span>
          </div>

          <div className="flex items-center gap-1.5 text-[11px] text-surface-muted">
            <span>Source: {weather.sourceLabel}</span>
            {weather.sourceUrl && (
              <a
                href={weather.sourceUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="text-forest hover:underline inline-flex items-center"
                aria-label="Weather data source"
              >
                <ExternalLink className="w-3 h-3" />
              </a>
            )}
          </div>
        </div>
      )}

      {/* Controls: Previous Crop + Sort By */}
      <div className="flex flex-col lg:flex-row lg:items-center lg:justify-between gap-3">
        <div className="flex flex-wrap items-center gap-2">
          <span className="text-xs font-bold text-surface-muted mr-1">Previous Crop:</span>
          {rotationCrops.map((crop) => {
            const active = selectedPrevCrop.toLowerCase() === crop.toLowerCase();
            return (
              <button
                key={crop}
                type="button"
                onClick={() => setSelectedPrevCrop(crop)}
                className={cn(
                  'inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full text-xs font-bold border transition-all cursor-pointer',
                  active
                    ? 'bg-forest text-white border-forest shadow-xs'
                    : 'bg-[#F8FAF7] text-surface-charcoal border-emerald-900/10 hover:border-forest/40'
                )}
              >
                <CommodityIcon commodity={crop} size={15} />
                <span>{crop}</span>
              </button>
            );
          })}
        </div>

        <div className="flex flex-wrap items-center gap-1.5">
          <span className="text-xs font-bold text-surface-muted flex items-center gap-1 mr-1">
            <SlidersHorizontal className="w-3.5 h-3.5" />
            Rank By:
          </span>
          {SORT_OPTIONS.map((opt) => (
            <button
              key={opt.value}
              type="button"
              onClick={() => setSortBy(opt.value)}
              className={cn(
                'px-3 py-1.5 rounded-full text-xs font-bold border transition-colors cursor-pointer',
                sortBy === opt.value
                  ? 'bg-forest-deep text-white border-forest-deep'
                  : 'bg-[#F8FAF7] text-surface-charcoal border-emerald-900/10 hover:border-forest/40'
              )}
            >
              {opt.label}
            </button>
          ))}
        </div>
      </div>

      {/* Missing Context Warnings */}
      {data && data.missingContextWarnings.length > 0 && (
        <div className="p-3.5 rounded-2xl bg-amber-50 border border-amber-200 space-y-1">
          <div className="flex items-center gap-2 text-xs font-bold text-amber-900">
            <AlertTriangle className="w-4 h-4 text-amber-600 shrink-0" />
            <span>Missing Field Inputs — Review Assumptions Below</span>
          </div>
          <ul className="list-disc pl-6 text-xs text-amber-900 space-y-0.5">
            {data.missingContextWarnings.map((warning, idx) => (
              <li key={idx}>{warning}</li>
            ))}
          </ul>
        </div>
      )}

      {/* Multi-Factor Recommendations */}
      {loading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <Skeleton variant="card" className="h-56" />
          <Skeleton variant="card" className="h-56" />
        </div>
      ) : error ? (
        <div className="p-4 rounded-2xl bg-red-50 border border-red-200 text-xs text-red-800">
          {error}
        </div>
      ) : data && data.suggestions.length > 0 ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {data.suggestions.map((item, index) => (
            <div
              key={item.slug}
              className="p-4 rounded-2xl bg-[#F8FAF7] border border-emerald-900/10 flex flex-col justify-between space-y-3"
            >
              <div className="space-y-3">
                <div className="flex items-center justify-between gap-2">
                  <Badge variant={index === 0 ? 'fresh' : 'neutral'} size="sm">
                    {index === 0 ? 'Top Recommendation' : `Rank #${index + 1}`}
                  </Badge>
                  <span className="text-[11px] font-mono font-bold text-forest bg-white px-2.5 py-0.5 rounded-full border border-emerald-900/10">
                    Score {item.compositeScore}/100
                  </span>
                </div>

                <div>
                  <div className="flex items-center gap-1.5 text-xs text-surface-muted mb-0.5">
                    <span>{data.previousCrop}</span>
                    <ArrowRight className="w-3 h-3" />
                    <span className="text-forest font-bold">Next Crop</span>
                  </div>
                  <h3 className="text-base font-extrabold text-surface-darkCharcoal flex items-center gap-1.5">
                    <Sprout className="w-4 h-4 text-forest shrink-0" />
                    <span>{item.recommendedNextCrop}</span>
                  </h3>
                  <span className="text-[11px] text-surface-muted block">
                    Botanical Group: {item.recommendedFamily}
                  </span>
                </div>

                {/* 3-Pillar Breakdown */}
                <div className="grid grid-cols-3 gap-1.5 text-center">
                  <div className="bg-white rounded-xl p-1.5 border border-emerald-900/10">
                    <span className="text-[9px] font-bold uppercase text-surface-muted block">Agronomy</span>
                    <span className="text-xs font-extrabold text-surface-darkCharcoal">{item.agronomyScore}/40</span>
                  </div>
                  <div className="bg-white rounded-xl p-1.5 border border-emerald-900/10">
                    <span className="text-[9px] font-bold uppercase text-surface-muted block">Weather</span>
                    <span className="text-xs font-extrabold text-surface-darkCharcoal">{item.weatherScore}/30</span>
                  </div>
                  <div className="bg-white rounded-xl p-1.5 border border-emerald-900/10">
                    <span className="text-[9px] font-bold uppercase text-surface-muted block">Profit</span>
                    <span className="text-xs font-extrabold text-surface-darkCharcoal">{item.profitScore}/30</span>
                  </div>
                </div>

                {/* Economic Profit Card */}
                <div className="bg-white rounded-xl p-3 border border-emerald-900/10 space-y-1.5">
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-[10px] font-bold uppercase tracking-wider text-surface-muted flex items-center gap-1">
                      <TrendingUp className="w-3 h-3 text-forest" />
                      Est. Net / Acre
                    </span>
                    <span className="text-[10px] font-bold text-forest bg-forest-lightSage px-2 py-0.5 rounded-full">
                      {item.priceBasisLabel}
                    </span>
                  </div>
                  <p className="text-sm font-extrabold text-forest">
                    {formatInr(item.estimatedNetMinPerAcre)} – {formatInr(item.estimatedNetMaxPerAcre)}
                  </p>
                  {item.estimatedTotalNetMinForFarm !== null &&
                    item.estimatedTotalNetMaxForFarm !== null &&
                    data.landAreaAcres && (
                      <p className="text-[11px] font-semibold text-surface-darkCharcoal">
                        For {data.landAreaAcres} acres: {formatInr(item.estimatedTotalNetMinForFarm)} –{' '}
                        {formatInr(item.estimatedTotalNetMaxForFarm)}
                      </p>
                    )}
                  <p className="text-[10px] text-surface-muted">
                    Ref. Price: {formatInr(item.estimatedPricePerQuintal)}/q | Yield: {item.expectedYieldMinQAcre}–
                    {item.expectedYieldMaxQAcre} q/acre | Est. Cost: {formatInr(item.estimatedCostPerAcre)}/acre
                  </p>
                </div>

                {/* Weather Fit Summary */}
                <p className="text-[11px] text-surface-charcoal bg-white/80 border border-emerald-900/10 px-2.5 py-1.5 rounded-xl flex items-start gap-1.5">
                  <CloudRain className="w-3.5 h-3.5 text-forest shrink-0 mt-0.5" />
                  <span>{item.weatherFitSummary}</span>
                </p>

                {item.matchedConditions.length > 0 && (
                  <div className="flex flex-wrap gap-1.5">
                    {item.matchedConditions.map((cond, idx) => (
                      <span
                        key={idx}
                        className="inline-flex items-center gap-1 text-[10px] font-semibold bg-white text-forest px-2 py-0.5 rounded-full border border-emerald-900/10"
                      >
                        <CheckCircle2 className="w-3 h-3" />
                        {cond}
                      </span>
                    ))}
                  </div>
                )}

                <div className="text-xs text-surface-charcoal space-y-1.5">
                  <p>
                    <strong className="text-surface-darkCharcoal">Why Suggested: </strong>
                    {item.agronomicRationale}
                  </p>
                  <p>
                    <strong className="text-surface-darkCharcoal">Soil Benefit: </strong>
                    {item.soilBenefitSummary}
                  </p>
                  <p className="text-[11px] text-amber-900 bg-amber-50/70 border border-amber-200/70 p-2 rounded-xl">
                    <strong>Caveat: </strong>
                    {item.cautionsAndLimitations}
                  </p>
                </div>
              </div>

              <div className="pt-2 border-t border-emerald-900/10 space-y-1 text-[10px] text-surface-muted">
                <div className="flex items-center justify-between gap-2">
                  <span className="flex items-center gap-1 font-medium text-surface-charcoal truncate max-w-[78%]">
                    <BookOpen className="w-3 h-3 text-forest shrink-0" />
                    <span className="truncate">{item.sourceLabel}</span>
                  </span>
                  <span className="font-mono shrink-0">
                    {new Date(item.lastVerifiedAt).toLocaleDateString('en-IN', {
                      month: 'short',
                      year: 'numeric',
                    })}
                  </span>
                </div>
                <p className="truncate text-[10px] text-surface-muted">
                  Economics: {item.economicSourceLabel}
                </p>
              </div>
            </div>
          ))}
        </div>
      ) : null}

      {/* Non-Guarantee Disclaimer */}
      {data && (
        <div className="flex items-start gap-2.5 p-3.5 rounded-2xl bg-[#F8FAF7] border border-emerald-900/10 text-xs text-surface-muted">
          <ShieldAlert className="w-4 h-4 text-forest shrink-0 mt-0.5" />
          <span>{data.advisoryDisclaimer}</span>
        </div>
      )}
    </div>
  );
};
