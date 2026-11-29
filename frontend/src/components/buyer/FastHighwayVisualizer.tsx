import React from 'react';
import { Fuel, TrendingUp, ShieldCheck, Zap } from 'lucide-react';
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
  // Compute positions along SVG line (width 800, height 120)
  const svgWidth = 800;
  const paddingX = 70;
  const usableWidth = svgWidth - 2 * paddingX;
  const centerY = 65;

  const getPositionX = (km: number) => {
    const fraction = totalDistanceKm > 0 ? Math.min(1.0, Math.max(0.0, km / totalDistanceKm)) : 0.5;
    return paddingX + fraction * usableWidth;
  };

  // Group buyers by approximate milestone
  const buyerMarkers = buyers.map((buyer, idx) => {
    let km = buyer.distanceFromOriginKm || (idx + 1) * 15;
    if (buyer.stage === 'ORIGIN') km = Math.min(km, 12);
    if (buyer.stage === 'DESTINATION') km = Math.max(km, totalDistanceKm - 10);
    const cx = getPositionX(km);
    return { buyer, cx, cy: centerY };
  });

  return (
    <div className="bg-gradient-to-br from-stone-900 via-stone-950 to-stone-900 text-stone-100 rounded-2xl p-5 border border-stone-800 shadow-lg overflow-hidden relative">
      {/* Visualizer Header */}
      <div className="flex flex-wrap items-center justify-between gap-3 mb-2">
        <div className="flex items-center gap-2">
          <div className="p-1.5 rounded-lg bg-emerald-500/20 text-emerald-400 border border-emerald-500/30">
            <Zap className="w-4 h-4 text-emerald-400" />
          </div>
          <div>
            <h4 className="text-xs font-bold uppercase tracking-wider text-emerald-400">
              Corridor Route Matrix
            </h4>
            <div className="text-sm font-semibold text-stone-200">
              {highwayCorridor} Highway Drive Path ({Math.round(totalDistanceKm)} km)
            </div>
          </div>
        </div>

        <div className="flex items-center gap-4 text-xs">
          <div className="flex items-center gap-1.5 text-emerald-400 bg-emerald-950/60 px-2.5 py-1 rounded-full border border-emerald-800/60">
            <TrendingUp className="w-3.5 h-3.5" />
            <span>Direct En-Route Premium</span>
          </div>
          <div className="flex items-center gap-1.5 text-amber-400 bg-amber-950/60 px-2.5 py-1 rounded-full border border-amber-800/60">
            <Fuel className="w-3.5 h-3.5" />
            <span>Up to 50% Fuel Transit Savings</span>
          </div>
        </div>
      </div>

      {/* SVG Canvas Track */}
      <div className="w-full overflow-x-auto py-2">
        <svg
          viewBox={`0 0 ${svgWidth} 130`}
          className="w-full min-w-[650px] h-32 select-none"
          xmlns="http://www.w3.org/2000/svg"
        >
          <defs>
            <linearGradient id="highwayGradient" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" stopColor="#10B981" />
              <stop offset="50%" stopColor="#F59E0B" />
              <stop offset="100%" stopColor="#6366F1" />
            </linearGradient>
            <filter id="glow" x="-20%" y="-20%" width="140%" height="140%">
              <feGaussianBlur stdDeviation="3" result="glow" />
              <feComposite in="SourceGraphic" in2="glow" operator="over" />
            </filter>
          </defs>

          {/* Highway Bed Line */}
          <line
            x1={paddingX}
            y1={centerY}
            x2={svgWidth - paddingX}
            y2={centerY}
            stroke="#27272A"
            strokeWidth="10"
            strokeLinecap="round"
          />

          {/* Route Active Colored Vector */}
          <line
            x1={paddingX}
            y1={centerY}
            x2={svgWidth - paddingX}
            y2={centerY}
            stroke="url(#highwayGradient)"
            strokeWidth="4"
            strokeLinecap="round"
          />

          {/* Center Road Dash */}
          <line
            x1={paddingX}
            y1={centerY}
            x2={svgWidth - paddingX}
            y2={centerY}
            stroke="#FFFFFF"
            strokeWidth="1.5"
            strokeDasharray="6 8"
            opacity="0.6"
          />

          {/* Origin Node */}
          <g transform={`translate(${paddingX}, ${centerY})`}>
            <circle r="14" fill="#10B981" opacity="0.25" className="animate-ping" />
            <circle r="10" fill="#10B981" stroke="#064E3B" strokeWidth="2" />
            <circle r="4" fill="#FFFFFF" />
            <text y="-20" textAnchor="middle" fill="#A7F3D0" fontSize="11" fontWeight="700">
              {originDistrict}
            </text>
            <text y="24" textAnchor="middle" fill="#9CA3AF" fontSize="10">
              0 km (Origin)
            </text>
          </g>

          {/* Destination Node */}
          <g transform={`translate(${svgWidth - paddingX}, ${centerY})`}>
            <circle r="14" fill="#6366F1" opacity="0.25" />
            <circle r="10" fill="#6366F1" stroke="#312E81" strokeWidth="2" />
            <circle r="4" fill="#FFFFFF" />
            <text y="-20" textAnchor="middle" fill="#C7D2FE" fontSize="11" fontWeight="700">
              {destinationDistrict}
            </text>
            <text y="24" textAnchor="middle" fill="#9CA3AF" fontSize="10">
              {Math.round(totalDistanceKm)} km (Mandi)
            </text>
          </g>

          {/* Mid-Transit Milestone (Hoskote / Waypoint) */}
          <g transform={`translate(${svgWidth / 2}, ${centerY})`}>
            <circle r="6" fill="#F59E0B" stroke="#78350F" strokeWidth="1.5" />
            <text y="-18" textAnchor="middle" fill="#FDE68A" fontSize="10" fontWeight="600">
              En-Route Waypoint
            </text>
            <text y="22" textAnchor="middle" fill="#9CA3AF" fontSize="9">
              ~{Math.round(totalDistanceKm / 2)} km
            </text>
          </g>

          {/* Buyer Waypoint Dots */}
          {buyerMarkers.map(({ buyer, cx, cy }, i) => {
            const isTop = i % 2 === 0;
            const bubbleY = isTop ? cy - 28 : cy + 28;
            return (
              <g
                key={buyer.id}
                className="cursor-pointer group"
                onClick={() => onSelectBuyer && onSelectBuyer(buyer)}
              >
                {/* Pin Stem */}
                <line
                  x1={cx}
                  y1={cy}
                  x2={cx}
                  y2={bubbleY + (isTop ? 6 : -6)}
                  stroke="#F59E0B"
                  strokeWidth="1.2"
                  strokeDasharray="2 2"
                />

                {/* Marker Dot */}
                <circle
                  cx={cx}
                  cy={cy}
                  r="5"
                  fill="#F59E0B"
                  stroke="#FFFFFF"
                  strokeWidth="1.5"
                  className="transition-transform group-hover:scale-125"
                />

                {/* Buyer Tag Bubble */}
                <rect
                  x={cx - 42}
                  y={isTop ? bubbleY - 14 : bubbleY - 2}
                  width="84"
                  height="16"
                  rx="8"
                  fill="#1C1917"
                  stroke="#44403C"
                  strokeWidth="1"
                  className="group-hover:stroke-amber-400 group-hover:fill-stone-900 transition-colors"
                />
                <text
                  x={cx}
                  y={isTop ? bubbleY - 3 : bubbleY + 9}
                  textAnchor="middle"
                  fill="#FCD34D"
                  fontSize="8.5"
                  fontWeight="600"
                  className="group-hover:fill-amber-300 pointer-events-none"
                >
                  {buyer.commodities[0]?.quotedPricePerKg
                    ? `₹${buyer.commodities[0].quotedPricePerKg}/kg`
                    : 'Buyer Deal'}
                </text>
              </g>
            );
          })}
        </svg>
      </div>

      {/* Corridor Legend & Safety Note */}
      <div className="flex flex-wrap items-center justify-between text-[11px] text-stone-400 pt-2 border-t border-stone-800/80">
        <div className="flex items-center gap-2">
          <ShieldCheck className="w-3.5 h-3.5 text-emerald-400" />
          <span>All shown corridor buyers carry verified APMC or FSSAI trade credentials</span>
        </div>
        <div>
          Click any buyer node along the highway to trigger an instant deal financial audit
        </div>
      </div>
    </div>
  );
};
