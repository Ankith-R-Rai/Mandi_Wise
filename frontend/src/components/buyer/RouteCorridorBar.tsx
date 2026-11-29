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
    <div className="bg-white/90 dark:bg-stone-900/90 backdrop-blur-md border border-stone-200 dark:border-stone-800 rounded-2xl p-5 shadow-sm">
      {/* Header Info */}
      <div className="flex flex-wrap items-center justify-between gap-3 mb-4 pb-3 border-b border-stone-100 dark:border-stone-800">
        <div className="flex items-center gap-2.5">
          <div className="p-2 bg-emerald-50 dark:bg-emerald-950/60 text-emerald-700 dark:text-emerald-400 rounded-xl border border-emerald-200/50 dark:border-emerald-800/50">
            <Navigation className="w-5 h-5 animate-pulse" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <span className="text-xs font-bold uppercase tracking-wider text-emerald-700 dark:text-emerald-400 bg-emerald-100 dark:bg-emerald-900/50 px-2.5 py-0.5 rounded-full">
                {highwayCorridor} Transit Corridor
              </span>
              <span className="text-xs text-stone-500 dark:text-stone-400 font-medium">
                {Math.round(totalDistanceKm)} km total route
              </span>
            </div>
            <h3 className="text-base font-bold text-stone-900 dark:text-stone-100 flex items-center gap-1.5 mt-0.5">
              <span>{originDistrict}</span>
              <ArrowRight className="w-4 h-4 text-stone-400" />
              <span>{destinationDistrict}</span>
            </h3>
            {waypoints && waypoints.length > 2 && (
              <div className="text-[11px] text-stone-500 dark:text-stone-400 mt-0.5 font-medium capitalize">
                Via: {waypoints.slice(1, -1).join(', ')}
              </div>
            )}
          </div>
        </div>

        {/* Total found badge */}
        <div className="flex items-center gap-2">
          <span className="text-xs text-stone-500 dark:text-stone-400">Total Corridor Discovery:</span>
          <span className="inline-flex items-center gap-1.5 bg-emerald-600 text-white font-bold text-xs px-3 py-1.5 rounded-full shadow-sm">
            <Store className="w-3.5 h-3.5" />
            {buyerCounts.total} Buyers Ready
          </span>
        </div>
      </div>

      {/* Transit Stage Stepper Bar */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
        {/* Origin Stage */}
        <button
          onClick={() => onSelectStage(selectedStage === 'ORIGIN' ? null : 'ORIGIN')}
          className={cn(
            'flex items-center justify-between p-3.5 rounded-xl border transition-all text-left group',
            selectedStage === 'ORIGIN'
              ? 'bg-emerald-50 dark:bg-emerald-950/50 border-emerald-500 ring-2 ring-emerald-500/20 shadow-sm'
              : 'bg-stone-50 dark:bg-stone-800/60 border-stone-200 dark:border-stone-700/60 hover:border-emerald-300 dark:hover:border-emerald-700'
          )}
        >
          <div className="flex items-center gap-3">
            <div className="w-8 h-8 rounded-full bg-emerald-100 dark:bg-emerald-900/60 text-emerald-800 dark:text-emerald-300 flex items-center justify-center font-bold text-xs shrink-0">
              1
            </div>
            <div>
              <div className="text-[11px] font-semibold uppercase tracking-wider text-stone-500 dark:text-stone-400">
                Origin District
              </div>
              <div className="font-bold text-sm text-stone-900 dark:text-stone-100">
                {originDistrict}
              </div>
              <div className="text-[11px] text-stone-500 dark:text-stone-400">
                0 - 15 km hub zone
              </div>
            </div>
          </div>
          <div className="text-right">
            <span className={cn(
              'inline-block px-2.5 py-1 rounded-full text-xs font-bold transition-colors',
              buyerCounts.origin > 0
                ? 'bg-emerald-100 dark:bg-emerald-900/50 text-emerald-800 dark:text-emerald-300'
                : 'bg-stone-200 dark:bg-stone-700 text-stone-500'
            )}>
              {buyerCounts.origin} Buyers
            </span>
          </div>
        </button>

        {/* En-Route Highway Stage */}
        <button
          onClick={() => onSelectStage(selectedStage === 'EN_ROUTE' ? null : 'EN_ROUTE')}
          className={cn(
            'flex items-center justify-between p-3.5 rounded-xl border transition-all text-left group relative overflow-hidden',
            selectedStage === 'EN_ROUTE'
              ? 'bg-emerald-50 dark:bg-emerald-950/50 border-emerald-500 ring-2 ring-emerald-500/20 shadow-sm'
              : 'bg-stone-50 dark:bg-stone-800/60 border-stone-200 dark:border-stone-700/60 hover:border-emerald-300 dark:hover:border-emerald-700'
          )}
        >
          <div className="flex items-center gap-3">
            <div className="w-8 h-8 rounded-full bg-amber-100 dark:bg-amber-900/60 text-amber-800 dark:text-amber-300 flex items-center justify-center font-bold text-xs shrink-0">
              2
            </div>
            <div>
              <div className="text-[11px] font-semibold uppercase tracking-wider text-amber-600 dark:text-amber-400">
                En-Route Waypoints
              </div>
              <div className="font-bold text-sm text-stone-900 dark:text-stone-100">
                Highway Corridors
              </div>
              <div className="text-[11px] text-stone-500 dark:text-stone-400">
                Dhabas & Mid-Transit Hubs
              </div>
            </div>
          </div>
          <div className="text-right">
            <span className={cn(
              'inline-block px-2.5 py-1 rounded-full text-xs font-bold transition-colors',
              buyerCounts.enRoute > 0
                ? 'bg-amber-100 dark:bg-amber-900/50 text-amber-800 dark:text-amber-300'
                : 'bg-stone-200 dark:bg-stone-700 text-stone-500'
            )}>
              {buyerCounts.enRoute} En-Route
            </span>
          </div>
        </button>

        {/* Destination Stage */}
        <button
          onClick={() => onSelectStage(selectedStage === 'DESTINATION' ? null : 'DESTINATION')}
          className={cn(
            'flex items-center justify-between p-3.5 rounded-xl border transition-all text-left group',
            selectedStage === 'DESTINATION'
              ? 'bg-emerald-50 dark:bg-emerald-950/50 border-emerald-500 ring-2 ring-emerald-500/20 shadow-sm'
              : 'bg-stone-50 dark:bg-stone-800/60 border-stone-200 dark:border-stone-700/60 hover:border-emerald-300 dark:hover:border-emerald-700'
          )}
        >
          <div className="flex items-center gap-3">
            <div className="w-8 h-8 rounded-full bg-indigo-100 dark:bg-indigo-900/60 text-indigo-800 dark:text-indigo-300 flex items-center justify-center font-bold text-xs shrink-0">
              3
            </div>
            <div>
              <div className="text-[11px] font-semibold uppercase tracking-wider text-indigo-600 dark:text-indigo-400">
                Destination District
              </div>
              <div className="font-bold text-sm text-stone-900 dark:text-stone-100">
                {destinationDistrict}
              </div>
              <div className="text-[11px] text-stone-500 dark:text-stone-400">
                Terminal City & Bulk Buyers
              </div>
            </div>
          </div>
          <div className="text-right">
            <span className={cn(
              'inline-block px-2.5 py-1 rounded-full text-xs font-bold transition-colors',
              buyerCounts.destination > 0
                ? 'bg-indigo-100 dark:bg-indigo-900/50 text-indigo-800 dark:text-indigo-300'
                : 'bg-stone-200 dark:bg-stone-700 text-stone-500'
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
            className="text-xs text-emerald-700 dark:text-emerald-400 hover:underline font-semibold"
          >
            Show All Sections ({buyerCounts.total} buyers)
          </button>
        </div>
      )}
    </div>
  );
};
