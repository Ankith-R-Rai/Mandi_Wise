import React, { useState } from 'react';
import {
  BookOpen,
  ExternalLink,
  MapPin,
  CalendarClock,
  ChevronDown,
  ChevronUp,
  CheckCircle2,
  AlertCircle,
} from 'lucide-react';
import type { AgriculturalInsight } from '../../types/schemesInsights';
import { Badge } from '../ui/Badge';
import { CommodityIcon } from '../ui/CommodityIcon';

interface InsightCardProps {
  insight: AgriculturalInsight;
}

const CATEGORY_LABELS: Record<string, string> = {
  CROP_MANAGEMENT: 'Crop Management',
  SOIL_HEALTH: 'Soil Health',
  PEST_DISEASE: 'Pest & Disease IDM',
  POST_HARVEST: 'Post-Harvest & Curing',
  WATER_IRRIGATION: 'Water & Irrigation',
  MARKET_READINESS: 'Market Readiness',
};

const RELIABILITY_UI: Record<
  AgriculturalInsight['reliabilityTier'],
  { label: string; variant: 'fresh' | 'info' | 'warning' }
> = {
  OFFICIAL_EXTENSION: { label: 'Official Extension', variant: 'fresh' },
  EDUCATIONAL_GENERAL: { label: 'General Educational', variant: 'info' },
  UNVERIFIED: { label: 'Unverified Note', variant: 'warning' },
};

export const InsightCard: React.FC<InsightCardProps> = ({ insight }) => {
  const [expanded, setExpanded] = useState(false);
  const rel = RELIABILITY_UI[insight.reliabilityTier] || RELIABILITY_UI.EDUCATIONAL_GENERAL;

  const formattedDate = new Date(insight.lastVerifiedAt).toLocaleDateString('en-IN', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  });

  return (
    <div className="bg-white border border-emerald-900/10 hover:border-forest/40 rounded-2xl p-5 shadow-sm transition-all flex flex-col justify-between space-y-4">
      <div className="space-y-3">
        {/* Top Badges */}
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="flex flex-wrap items-center gap-1.5">
            <Badge variant={rel.variant} size="sm">
              {rel.label}
            </Badge>
            <span className="text-[11px] font-semibold text-surface-muted bg-[#F8FAF7] px-2.5 py-0.5 rounded-full border border-emerald-900/10">
              {CATEGORY_LABELS[insight.category] || insight.category}
            </span>
          </div>

          {insight.personalizedMatch ? (
            <span className="inline-flex items-center gap-1 text-[10px] font-bold text-forest bg-forest-lightSage px-2 py-0.5 rounded-full border border-forest-sage">
              <CheckCircle2 className="w-3 h-3" />
              Matched to Context
            </span>
          ) : (
            <span className="text-[10px] font-semibold text-surface-muted bg-[#F8FAF7] px-2 py-0.5 rounded-full border border-emerald-900/10">
              General Guidance
            </span>
          )}
        </div>

        {/* Title & Region */}
        <div>
          <h3 className="text-base font-extrabold text-surface-darkCharcoal leading-snug">
            {insight.title}
          </h3>
          <div className="flex flex-wrap items-center gap-2 mt-1.5 text-[11px] text-surface-muted">
            <span className="inline-flex items-center gap-1 font-medium text-surface-charcoal">
              <MapPin className="w-3 h-3 text-forest" />
              {insight.districtSpecific && insight.district
                ? `${insight.district} District Specific`
                : 'Karnataka-Wide Guidance'}
            </span>
          </div>
        </div>

        {/* Commodity Tags */}
        {insight.commodities.length > 0 && (
          <div className="flex flex-wrap items-center gap-1.5">
            {insight.commodities.map((comm) => (
              <span
                key={comm}
                className="inline-flex items-center gap-1 text-[11px] font-semibold bg-[#F8FAF7] text-surface-darkCharcoal px-2.5 py-0.5 rounded-full border border-emerald-900/10"
              >
                <CommodityIcon commodity={comm} size={13} />
                <span>{comm}</span>
              </span>
            ))}
          </div>
        )}

        {/* Summary & Expandable Advisory */}
        <p className="text-xs font-medium text-surface-darkCharcoal leading-relaxed">
          {insight.summary}
        </p>

        {expanded && (
          <div className="p-3.5 rounded-xl bg-[#F8FAF7] border border-emerald-900/10 text-xs text-surface-charcoal leading-relaxed">
            {insight.content}
          </div>
        )}

        <button
          type="button"
          onClick={() => setExpanded(!expanded)}
          className="inline-flex items-center gap-1 text-xs font-bold text-forest hover:underline cursor-pointer"
        >
          {expanded ? (
            <>
              <span>Hide Full Extension Note</span>
              <ChevronUp className="w-3.5 h-3.5" />
            </>
          ) : (
            <>
              <span>Read Full Extension Note</span>
              <ChevronDown className="w-3.5 h-3.5" />
            </>
          )}
        </button>

        {insight.outdated && (
          <div className="flex items-center gap-1.5 text-[11px] text-amber-800 bg-amber-50 border border-amber-200 p-2 rounded-xl">
            <AlertCircle className="w-3.5 h-3.5 shrink-0" />
            <span>Advisory verification older than 12 months — verify with local RSK.</span>
          </div>
        )}
      </div>

      {/* Footer Attribution */}
      <div className="pt-3 border-t border-emerald-900/10 flex flex-wrap items-center justify-between gap-2 text-[11px] text-surface-muted">
        <span className="flex items-center gap-1 font-medium text-surface-charcoal truncate max-w-[70%]">
          <BookOpen className="w-3.5 h-3.5 text-forest shrink-0" />
          <span className="truncate">{insight.sourceLabel}</span>
        </span>

        <div className="flex items-center gap-2">
          <span className="flex items-center gap-1 font-mono text-[10px]">
            <CalendarClock className="w-3 h-3" />
            {formattedDate}
          </span>
          {insight.sourceUrl && (
            <a
              href={insight.sourceUrl}
              target="_blank"
              rel="noopener noreferrer"
              title="Open Research / Official Source"
              className="text-forest hover:text-forest-deep"
            >
              <ExternalLink className="w-3.5 h-3.5" />
            </a>
          )}
        </div>
      </div>
    </div>
  );
};
