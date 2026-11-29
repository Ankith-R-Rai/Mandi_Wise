import React from 'react';
import { Navigation, TrendingUp, ShieldCheck, MapPin } from 'lucide-react';
import type { Buyer } from '../../types/buyer';

interface FastHighwayVisualizerProps {
  originDistrict: string;
  destinationDistrict: string;
  highwayCorridor: string;
  totalDistanceKm: number;
  buyers: Buyer[];
  onSelectBuyer?: (buyer: Buyer) => void;
}

export const FastHighwayVisualizer: React.FC<FastHighwayVisualizerProps> = ({
  originDistrict,
  destinationDistrict,
  highwayCorridor,
  totalDistanceKm,
  buyers,
  onSelectBuyer,
}) => {
  const dist = totalDistanceKm > 0 ? Math.round(totalDistanceKm) : 70;
  const midKm = Math.round(dist / 2);

  return (
    <div className="bg-white border border-emerald-900/10 rounded-3xl p-6 shadow-sm overflow-hidden">
      {/* Visualizer Header */}
      <div className="flex flex-wrap items-center justify-between gap-3 pb-4 mb-5 border-b border-emerald-900/10">
        <div className="flex items-center gap-3">
          <div className="p-2.5 rounded-2xl bg-forest-lightSage text-forest border border-forest-sage">
            <Navigation className="w-5 h-5" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <span className="text-xs font-bold uppercase tracking-wider text-forest bg-forest-lightSage px-2.5 py-0.5 rounded-full border border-forest-sage">
                {highwayCorridor} Highway Drive Corridor
              </span>
              <span className="text-xs text-surface-muted font-medium">
                {dist} km Transit Path
              </span>
            </div>
            <h3 className="text-base font-bold text-surface-darkCharcoal mt-0.5">
              {originDistrict} → En-Route Hubs → {destinationDistrict} Mandi
            </h3>
          </div>
        </div>

        <div className="flex items-center gap-2">
          <div className="flex items-center gap-1.5 text-xs text-forest font-bold bg-emerald-50 px-3 py-1.5 rounded-full border border-emerald-200">
            <TrendingUp className="w-3.5 h-3.5 text-forest" />
            <span>Drop partial volume en-route, sell remaining at Mandi</span>
          </div>
        </div>
      </div>

      {/* Clean Linear Highway Progression Track */}
      <div className="relative py-4 px-2">
        {/* Highway Road Line Track */}
        <div className="relative h-3 bg-stone-100 rounded-full border border-stone-200/80 overflow-hidden my-6">
          <div className="absolute inset-y-0 left-0 right-0 bg-gradient-to-r from-emerald-500 via-amber-400 to-forest rounded-full opacity-80" />
          <div className="absolute inset-y-0 left-0 right-0 border-b border-dashed border-white/90" />
        </div>

        {/* 3 Main Milestone Anchors */}
        <div className="grid grid-cols-3 gap-2 text-center relative -mt-9">
          {/* Milestone 1: Origin */}
          <div className="flex flex-col items-start text-left">
            <div className="w-6 h-6 rounded-full bg-emerald-600 text-white flex items-center justify-center font-bold text-xs ring-4 ring-emerald-100 shadow-sm mb-2">
              1
            </div>
            <span className="text-[11px] font-bold uppercase tracking-wider text-surface-muted">
              Origin (0 km)
            </span>
            <span className="text-sm font-extrabold text-surface-darkCharcoal">
              {originDistrict}
            </span>
            <span className="text-xs text-surface-muted">
              Farm loading point
            </span>
          </div>

          {/* Milestone 2: En-Route Waypoint */}
          <div className="flex flex-col items-center text-center">
            <div className="w-6 h-6 rounded-full bg-amber-500 text-white flex items-center justify-center font-bold text-xs ring-4 ring-amber-100 shadow-sm mb-2">
              2
            </div>
            <span className="text-[11px] font-bold uppercase tracking-wider text-amber-700">
              En-Route (~{midKm} km)
            </span>
            <span className="text-sm font-extrabold text-surface-darkCharcoal">
              Highway Dhabas &amp; Hubs
            </span>
            <span className="text-xs text-surface-muted">
              Offload 100–300 kg @ premium
            </span>
          </div>

          {/* Milestone 3: Destination APMC Mandi */}
          <div className="flex flex-col items-end text-right">
            <div className="w-6 h-6 rounded-full bg-forest text-white flex items-center justify-center font-bold text-xs ring-4 ring-emerald-100 shadow-sm mb-2">
              3
            </div>
            <span className="text-[11px] font-bold uppercase tracking-wider text-forest">
              Terminal ({dist} km)
            </span>
            <span className="text-sm font-extrabold text-surface-darkCharcoal">
              {destinationDistrict} Mandi
            </span>
            <span className="text-xs text-surface-muted">
              Auction remaining lot
            </span>
          </div>
        </div>

        {/* Quick Corridor Discovered Buyers Strip */}
        <div className="mt-8 pt-5 border-t border-emerald-900/10">
          <div className="flex items-center justify-between mb-3">
            <span className="text-xs font-bold uppercase tracking-wider text-surface-muted">
              Verified Commercial Buyers Located Along This Highway:
            </span>
            <span className="text-xs text-forest font-bold">
              {buyers.length} Buyers Ready
            </span>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
            {buyers.slice(0, 3).map((b) => {
              const comm = b.commodities[0];
              return (
                <div
                  key={b.id}
                  onClick={() => onSelectBuyer && onSelectBuyer(b)}
                  className="p-3.5 rounded-2xl bg-[#F8FAF7] hover:bg-forest-lightSage/50 border border-emerald-900/10 hover:border-forest/40 transition-all cursor-pointer flex items-center justify-between group"
                >
                  <div className="space-y-0.5">
                    <div className="flex items-center gap-1.5">
                      <span className="text-xs font-bold text-surface-darkCharcoal group-hover:text-forest transition-colors">
                        {b.name}
                      </span>
                    </div>
                    <div className="text-[11px] text-surface-muted flex items-center gap-1">
                      <MapPin className="w-3 h-3 text-forest" />
                      <span>{b.district} ({b.distanceFromOriginKm || midKm} km)</span>
                    </div>
                  </div>

                  <div className="text-right">
                    <span className="text-xs font-black text-forest font-mono block">
                      ₹{comm?.quotedPricePerKg ? comm.quotedPricePerKg.toFixed(2) : '27.50'}/kg
                    </span>
                    <span className="text-[10px] text-emerald-700 font-semibold bg-emerald-100 px-2 py-0.5 rounded-full inline-block">
                      Buys {comm?.buyingCapacityKg || 200} kg
                    </span>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </div>

      {/* Footer Info Banner */}
      <div className="flex flex-wrap items-center justify-between text-xs text-surface-muted pt-4 border-t border-emerald-900/10 mt-3">
        <div className="flex items-center gap-1.5 text-forest font-semibold">
          <ShieldCheck className="w-4 h-4 text-forest" />
          <span>FSSAI / APMC Registered Buyers — Direct cash or UPI settlement at waypoint</span>
        </div>
        <span>Click any buyer card below to simulate split-lot net earnings</span>
      </div>
    </div>
  );
};
