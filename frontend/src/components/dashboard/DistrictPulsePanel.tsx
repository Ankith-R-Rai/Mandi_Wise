import React from 'react';
import {
  CloudRain,
  Thermometer,
  Store,
  Landmark,
  Sprout,
  ArrowRight,
  ExternalLink,
} from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import type { FarmerDashboardData } from '../../types/dashboard';
import { CommodityIcon } from '../ui/CommodityIcon';
import { Badge } from '../ui/Badge';

interface DistrictPulsePanelProps {
  data: FarmerDashboardData;
}

const formatInr = (val: number) =>
  new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0,
  }).format(val);

export const DistrictPulsePanel: React.FC<DistrictPulsePanelProps> = ({ data }) => {
  const navigate = useNavigate();
  const weather = data.districtWeather;
  const topCrop = data.topNextCrop;

  return (
    <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">
      {/* Card 1: 14-Day Weather Outlook */}
      <div className="bg-white border border-emerald-900/10 rounded-3xl p-5 shadow-xs flex flex-col justify-between space-y-4">
        <div className="space-y-3">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2 text-forest">
              <div className="p-2 rounded-xl bg-forest-lightSage border border-forest-sage">
                <CloudRain className="w-4 h-4" />
              </div>
              <span className="text-xs font-extrabold uppercase tracking-wider">14-Day Weather</span>
            </div>
            {weather && (
              <Badge variant={weather.liveForecast ? 'fresh' : 'acceptable'} size="sm">
                {weather.liveForecast ? 'Live Forecast' : 'IMD Normal'}
              </Badge>
            )}
          </div>

          {weather ? (
            <div className="space-y-2">
              <p className="text-base font-extrabold text-surface-darkCharcoal">{weather.district}</p>
              <div className="grid grid-cols-2 gap-2.5">
                <div className="bg-[#F8FAF7] rounded-2xl p-3 border border-emerald-900/10">
                  <span className="text-[10px] font-bold uppercase text-surface-muted flex items-center gap-1">
                    <Thermometer className="w-3 h-3 text-forest" />
                    Temp Range
                  </span>
                  <span className="text-sm font-extrabold text-surface-darkCharcoal mt-0.5 block">
                    {weather.avgTempMinC}°C – {weather.avgTempMaxC}°C
                  </span>
                </div>
                <div className="bg-[#F8FAF7] rounded-2xl p-3 border border-emerald-900/10">
                  <span className="text-[10px] font-bold uppercase text-surface-muted flex items-center gap-1">
                    <CloudRain className="w-3 h-3 text-forest" />
                    Expected Rain
                  </span>
                  <span className="text-sm font-extrabold text-surface-darkCharcoal mt-0.5 block">
                    {weather.totalRain14dMm} mm ({weather.rainyDaysCount}d)
                  </span>
                </div>
              </div>
            </div>
          ) : (
            <p className="text-xs text-surface-muted">Weather forecast currently unavailable.</p>
          )}
        </div>

        {weather && (
          <div className="pt-3 border-t border-emerald-900/10 flex items-center justify-between text-[11px] text-surface-muted">
            <span className="truncate">{weather.sourceLabel}</span>
            {weather.sourceUrl && (
              <a
                href={weather.sourceUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="text-forest hover:underline inline-flex items-center gap-1 shrink-0 ml-2"
              >
                <span>Source</span>
                <ExternalLink className="w-3 h-3" />
              </a>
            )}
          </div>
        )}
      </div>

      {/* Card 2: District Spot APMC Prices */}
      <div className="bg-white border border-emerald-900/10 rounded-3xl p-5 shadow-xs flex flex-col justify-between space-y-4">
        <div className="space-y-3">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2 text-forest">
              <div className="p-2 rounded-xl bg-forest-lightSage border border-forest-sage">
                <Store className="w-4 h-4" />
              </div>
              <span className="text-xs font-extrabold uppercase tracking-wider">APMC Benchmarks</span>
            </div>
            <button
              type="button"
              onClick={() => navigate('/market-prices')}
              className="text-xs font-bold text-forest hover:underline inline-flex items-center gap-1 cursor-pointer"
            >
              <span>All Mandis</span>
              <ArrowRight className="w-3 h-3" />
            </button>
          </div>

          <div className="space-y-2">
            {data.districtMarketHighlights.map((item) => (
              <div
                key={item.commodityName}
                className="flex items-center justify-between bg-[#F8FAF7] px-3 py-2 rounded-2xl border border-emerald-900/10"
              >
                <div className="flex items-center gap-2 min-w-0">
                  <CommodityIcon commodity={item.commodityName} size={18} />
                  <div className="min-w-0">
                    <div className="flex items-center gap-1.5">
                      <p className="text-xs font-extrabold text-surface-darkCharcoal truncate">{item.commodityName}</p>
                      <Badge
                        variant={
                          item.freshnessStatus === 'FRESH'
                            ? 'fresh'
                            : item.freshnessStatus === 'ACCEPTABLE'
                            ? 'acceptable'
                            : 'stale'
                        }
                        size="sm"
                      >
                        {item.freshnessStatus}
                      </Badge>
                    </div>
                    <p className="text-[10px] text-surface-muted truncate">
                      {item.marketName}{!item.districtMatched ? ` (${item.district} fallback)` : ''} | {item.observationDate}
                    </p>
                  </div>
                </div>
                <div className="text-right shrink-0 ml-2">
                  <p className="text-xs font-extrabold text-forest">{formatInr(item.modalPrice)}/q</p>
                  <p className="text-[10px] text-surface-muted">{item.sourceLabel}</p>
                </div>
              </div>
            ))}
          </div>
        </div>

        <p className="pt-2 border-t border-emerald-900/10 text-[10px] text-surface-muted">
          Latest verified AGMARKNET / data.gov.in clearing rates {data.activeDistrict ? `near ${data.activeDistrict}` : 'across Karnataka'}.
        </p>
      </div>

      {/* Card 3: Eligible Schemes & Next Crop Preview */}
      <div className="bg-white border border-emerald-900/10 rounded-3xl p-5 shadow-xs flex flex-col justify-between space-y-4">
        <div className="space-y-3">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2 text-forest">
              <div className="p-2 rounded-xl bg-forest-lightSage border border-forest-sage">
                <Landmark className="w-4 h-4" />
              </div>
              <span className="text-xs font-extrabold uppercase tracking-wider">Schemes &amp; Next Crop</span>
            </div>
            <button
              type="button"
              onClick={() => navigate('/schemes-insights')}
              className="text-xs font-bold text-forest hover:underline inline-flex items-center gap-1 cursor-pointer"
            >
              <span>Open Hub</span>
              <ArrowRight className="w-3 h-3" />
            </button>
          </div>

          <div className="bg-[#F8FAF7] rounded-2xl p-3 border border-emerald-900/10 flex items-center justify-between">
            <div>
              <span className="text-[10px] font-bold uppercase text-surface-muted block">Potentially Eligible</span>
              <span className="text-lg font-extrabold text-forest">
                {data.eligibleSchemesCount} / {data.totalSchemesCount} Schemes
              </span>
            </div>
            <button
              type="button"
              onClick={() => navigate('/schemes-insights')}
              className="px-3 py-1.5 rounded-xl bg-white border border-emerald-900/10 text-xs font-bold text-surface-darkCharcoal hover:border-forest/40 cursor-pointer"
            >
              Review
            </button>
          </div>

          {topCrop && (
            <div className="bg-[#F8FAF7] rounded-2xl p-3 border border-emerald-900/10 space-y-1">
              <div className="flex items-center justify-between">
                <span className="text-[10px] font-bold uppercase text-surface-muted flex items-center gap-1">
                  <Sprout className="w-3 h-3 text-forest" />
                  Top Next Crop (after Tomato)
                </span>
                <span className="text-[10px] font-mono font-bold text-forest">Score {topCrop.compositeScore}/100</span>
              </div>
              <p className="text-xs font-extrabold text-surface-darkCharcoal">{topCrop.recommendedNextCrop}</p>
              <p className="text-[11px] font-semibold text-forest">
                Est. Net: {formatInr(topCrop.estimatedNetMinPerAcre)} – {formatInr(topCrop.estimatedNetMaxPerAcre)} / acre
              </p>
            </div>
          )}
        </div>

        <p className="pt-2 border-t border-emerald-900/10 text-[10px] text-surface-muted">
          Indicative estimates from official portals &amp; UAS Bengaluru / GoI 2025–26 benchmarks.
        </p>
      </div>
    </div>
  );
};
