import React from 'react';
import { Navigation, ArrowRight, Store } from 'lucide-react';
import { cn } from '../../utils/cn';

interface RouteCorridorBarProps {
  originDistrict: string;
  destinationDistrict: string;
  highwayCorridor: string;
  totalDistanceKm: number;
  waypoints: string[];
  selectedStage: string | null;
  onSelectStage: (stage: string | null) => void;
  buyerCounts: {
    origin: number;
    enRoute: number;
    destination: number;
    total: number;
  };
}

export const RouteCorridorBar: React.FC<RouteCorridorBarProps> = ({
  originDistrict,
  destinationDistrict,
  highwayCorridor,
  totalDistanceKm,
  waypoints,
  selectedStage,
  onSelectStage,
  buyerCounts,
}) => {
  return (
    <div className="bg-white border border-emerald-900/10 rounded-2xl p-5 shadow-sm">
      {/* Header Info */}
      <div className="flex flex-wrap items-center justify-between gap-3 mb-4 pb-3 border-b border-emerald-900/10">
        <div className="flex items-center gap-3">
          <div className="p-2.5 rounded-2xl bg-forest-lightSage text-forest border border-forest-sage">
            <Navigation className="w-5 h-5" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <span className="text-xs font-bold uppercase tracking-wider text-forest bg-forest-lightSage px-2.5 py-0.5 rounded-full border border-forest-sage">
                {highwayCorridor} Transit Corridor
              </span>
              <span className="text-xs text-surface-muted font-medium">
                {Math.round(totalDistanceKm)} km total route
              </span>
            </div>
            <h3 className="text-base font-bold text-surface-darkCharcoal flex items-center gap-1.5 mt-0.5">
              <span>{originDistrict}</span>
              <ArrowRight className="w-4 h-4 text-surface-muted" />
              <span>{destinationDistrict}</span>
            </h3>
            {waypoints && waypoints.length > 2 && (
              <div className="text-[11px] text-surface-muted mt-0.5 font-medium capitalize">
                Via: {waypoints.slice(1, -1).join(', ')}
              </div>
            )}
          </div>
        </div>

        {/* Total found badge */}
        <div className="flex items-center gap-2">
          <span className="text-xs text-surface-muted font-medium">Corridor Commercial Intake:</span>
          <span className="inline-flex items-center gap-1.5 bg-forest text-white font-bold text-xs px-3 py-1.5 rounded-full shadow-xs">
            <Store className="w-3.5 h-3.5" />
            {buyerCounts.total} Buyers Listed
          </span>
        </div>
      </div>

      {/* Transit Stage Stepper Bar */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
        {/* Origin Stage */}
        <button
          onClick={() => onSelectStage(selectedStage === 'ORIGIN' ? null : 'ORIGIN')}
          className={cn(
            'flex items-center justify-between p-3.5 rounded-xl border transition-all text-left group cursor-pointer',
            selectedStage === 'ORIGIN'
              ? 'bg-forest-lightSage/60 border-forest ring-2 ring-forest/20 shadow-xs'
              : 'bg-[#F9FAF8] border-emerald-900/10 hover:border-forest/40'
          )}
        >
          <div className="flex items-center gap-3">
            <div className="w-8 h-8 rounded-full bg-emerald-100 text-emerald-800 flex items-center justify-center font-bold text-xs shrink-0">
              1
            </div>
            <div>
              <div className="text-[11px] font-semibold uppercase tracking-wider text-surface-muted">
                Origin District
              </div>
              <div className="font-bold text-sm text-surface-darkCharcoal">
                {originDistrict}
              </div>
              <div className="text-[11px] text-surface-muted">
                0 - 15 km hub zone
              </div>
            </div>
          </div>
          <div className="text-right">
            <span className={cn(
              'inline-block px-2.5 py-1 rounded-full text-xs font-bold transition-colors',
              buyerCounts.origin > 0
                ? 'bg-emerald-100 text-emerald-800'
                : 'bg-stone-100 text-stone-400'
            )}>
              {buyerCounts.origin} Buyers
            </span>
          </div>
        </button>

        {/* En-Route Highway Stage */}
        <button
          onClick={() => onSelectStage(selectedStage === 'EN_ROUTE' ? null : 'EN_ROUTE')}
          className={cn(
            'flex items-center justify-between p-3.5 rounded-xl border transition-all text-left group cursor-pointer',
            selectedStage === 'EN_ROUTE'
              ? 'bg-amber-50 border-amber-500 ring-2 ring-amber-500/20 shadow-xs'
              : 'bg-[#F9FAF8] border-emerald-900/10 hover:border-amber-400'
          )}
        >
          <div className="flex items-center gap-3">
            <div className="w-8 h-8 rounded-full bg-amber-100 text-amber-800 flex items-center justify-center font-bold text-xs shrink-0">
              2
            </div>
            <div>
              <div className="text-[11px] font-semibold uppercase tracking-wider text-amber-700">
                En-Route Waypoints
              </div>
              <div className="font-bold text-sm text-surface-darkCharcoal">
                Highway Dhabas &amp; Hubs
              </div>
              <div className="text-[11px] text-surface-muted">
                Offload 100–300 kg lots
              </div>
            </div>
          </div>
          <div className="text-right">
            <span className={cn(
              'inline-block px-2.5 py-1 rounded-full text-xs font-bold transition-colors',
              buyerCounts.enRoute > 0
                ? 'bg-amber-100 text-amber-800'
                : 'bg-stone-100 text-stone-400'
            )}>
              {buyerCounts.enRoute} En-Route
            </span>
          </div>
        </button>

        {/* Destination Stage */}
        <button
          onClick={() => onSelectStage(selectedStage === 'DESTINATION' ? null : 'DESTINATION')}
          className={cn(
            'flex items-center justify-between p-3.5 rounded-xl border transition-all text-left group cursor-pointer',
            selectedStage === 'DESTINATION'
              ? 'bg-forest-lightSage/60 border-forest ring-2 ring-forest/20 shadow-xs'
              : 'bg-[#F9FAF8] border-emerald-900/10 hover:border-forest/40'
          )}
        >
          <div className="flex items-center gap-3">
            <div className="w-8 h-8 rounded-full bg-blue-100 text-blue-800 flex items-center justify-center font-bold text-xs shrink-0">
              3
            </div>
            <div>
              <div className="text-[11px] font-semibold uppercase tracking-wider text-blue-700">
                Destination APMC
              </div>
              <div className="font-bold text-sm text-surface-darkCharcoal">
                {destinationDistrict}
              </div>
              <div className="text-[11px] text-surface-muted">
                Auction remainder
              </div>
            </div>
          </div>
          <div className="text-right">
            <span className={cn(
              'inline-block px-2.5 py-1 rounded-full text-xs font-bold transition-colors',
              buyerCounts.destination > 0
                ? 'bg-blue-100 text-blue-800'
                : 'bg-stone-100 text-stone-400'
            )}>
              {buyerCounts.destination} Buyers
            </span>
          </div>
        </button>
      </div>

      {/* Filter reset helper if filtered */}
      {selectedStage && (
        <div className="mt-3 pt-2 text-right">
          <button
            onClick={() => onSelectStage(null)}
            className="text-xs text-forest hover:underline font-semibold cursor-pointer"
          >
            Show All Sections ({buyerCounts.total} buyers)
          </button>
        </div>
      )}
    </div>
  );
};
