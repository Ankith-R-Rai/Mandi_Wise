import React from 'react';
import {
  Building2,
  CheckCircle2,
  AlertTriangle,
  HelpCircle,
  XCircle,
  ExternalLink,
  CalendarClock,
  FileCheck2,
  ChevronRight,
} from 'lucide-react';
import type { EligibilityMatchStatus, SchemeSummary } from '../../types/schemesInsights';
import { Badge } from '../ui/Badge';
import { cn } from '../../utils/cn';

interface SchemeCardProps {
  scheme: SchemeSummary;
  onViewDetails: (schemeId: string) => void;
}

const MATCH_UI: Record<
  EligibilityMatchStatus,
  { label: string; variant: 'success' | 'warning' | 'error' | 'neutral'; icon: React.ReactNode }
> = {
  POTENTIALLY_ELIGIBLE: {
    label: 'Potentially Eligible',
    variant: 'success',
    icon: <CheckCircle2 className="w-3.5 h-3.5 text-semantic-success" />,
  },
  PARTIAL_MATCH_CHECK_CRITERIA: {
    label: 'Check Additional Criteria',
    variant: 'warning',
    icon: <AlertTriangle className="w-3.5 h-3.5 text-amber-600" />,
  },
  NOT_MATCHING_CRITERIA: {
    label: 'Criteria Mismatch',
    variant: 'error',
    icon: <XCircle className="w-3.5 h-3.5 text-semantic-error" />,
  },
  INSUFFICIENT_CONTEXT: {
    label: 'Add Farm Context',
    variant: 'neutral',
    icon: <HelpCircle className="w-3.5 h-3.5 text-surface-muted" />,
  },
};

const CATEGORY_LABELS: Record<string, string> = {
  INCOME_SUPPORT: 'Income Support',
  CROP_INSURANCE: 'Crop Insurance',
  IRRIGATION: 'Irrigation & Solar',
  SOIL_HEALTH: 'Soil Health',
  CREDIT: 'Crop Credit',
  HORTICULTURE: 'Horticulture & Storage',
  MARKET_LINKAGE: 'Market Linkage',
};

export const SchemeCard: React.FC<SchemeCardProps> = ({ scheme, onViewDetails }) => {
  const matchConfig = MATCH_UI[scheme.eligibilityMatch] || MATCH_UI.INSUFFICIENT_CONTEXT;
  const formattedDate = new Date(scheme.lastVerifiedAt).toLocaleDateString('en-IN', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  });

  const primaryExplanation =
    scheme.unmetCriteria[0] ||
    scheme.matchReasons[0] ||
    (scheme.missingContextFields.length > 0
      ? `Provide ${scheme.missingContextFields.join(', ')} above to check full rule fit.`
      : scheme.eligibilitySummary);

  return (
    <div className="bg-white border border-emerald-900/10 hover:border-forest/40 rounded-2xl p-5 shadow-sm hover:shadow-md transition-all flex flex-col justify-between">
      <div className="space-y-3.5">
        {/* Top Metadata & Match Status */}
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="flex flex-wrap items-center gap-1.5">
            <Badge variant={scheme.level === 'STATE' ? 'fresh' : 'info'} size="sm">
              {scheme.level === 'STATE' ? 'Karnataka State' : 'Central Scheme'}
            </Badge>
            <span className="text-[11px] font-semibold text-surface-muted bg-[#F8FAF7] px-2.5 py-0.5 rounded-full border border-emerald-900/10">
              {CATEGORY_LABELS[scheme.category] || scheme.category}
            </span>
          </div>

          <Badge variant={matchConfig.variant} size="sm" className="gap-1">
            {matchConfig.icon}
            <span>{matchConfig.label}</span>
          </Badge>
        </div>

        {/* Outdated / Review Warning */}
        {scheme.outdated && (
          <div className="flex items-start gap-2 p-2.5 rounded-xl bg-amber-50 border border-amber-200 text-[11px] text-amber-900">
            <AlertTriangle className="w-3.5 h-3.5 text-amber-600 shrink-0 mt-0.5" />
            <span>
              {scheme.verificationNotice ||
                'Verification record requires confirmation on the official government portal.'}
            </span>
          </div>
        )}

        {/* Title & Department */}
        <div>
          <h3 className="text-base font-extrabold text-surface-darkCharcoal leading-snug">
            {scheme.name}
          </h3>
          <div className="flex items-center gap-1.5 text-[11px] text-surface-muted mt-1">
            <Building2 className="w-3.5 h-3.5 text-forest shrink-0" />
            <span className="line-clamp-1">{scheme.administeringDepartment}</span>
          </div>
        </div>

        {/* Benefit Box */}
        <div className="p-3.5 rounded-xl bg-[#F8FAF7] border border-emerald-900/10 space-y-1">
          <span className="text-[10px] font-bold uppercase tracking-wider text-forest block">
            Published Benefit Summary
          </span>
          <p className="text-xs font-semibold text-surface-darkCharcoal leading-relaxed">
            {scheme.benefitsSummary}
          </p>
        </div>

        {/* Dynamic Context Explanation */}
        <div
          className={cn(
            'text-xs p-3 rounded-xl border',
            scheme.unmetCriteria.length > 0
              ? 'bg-red-50/60 border-red-200 text-red-900'
              : scheme.eligibilityMatch === 'POTENTIALLY_ELIGIBLE'
              ? 'bg-emerald-50/70 border-emerald-200 text-emerald-900'
              : 'bg-[#F8FAF7] border-emerald-900/10 text-surface-charcoal'
          )}
        >
          <span className="font-bold block text-[10px] uppercase tracking-wider mb-0.5">
            {scheme.unmetCriteria.length > 0
              ? 'Mismatch Note'
              : scheme.eligibilityMatch === 'POTENTIALLY_ELIGIBLE'
              ? 'Context Match Basis'
              : 'Context Status'}
          </span>
          <p className="leading-relaxed">{primaryExplanation}</p>
        </div>
      </div>

      {/* Footer: Source + Actions */}
      <div className="pt-4 mt-4 border-t border-emerald-900/10 space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-2 text-[11px] text-surface-muted">
          <span className="flex items-center gap-1 font-medium text-surface-charcoal truncate max-w-[65%]">
            <FileCheck2 className="w-3.5 h-3.5 text-forest shrink-0" />
            <span className="truncate">{scheme.officialSourceLabel}</span>
          </span>
          <span className="flex items-center gap-1 font-mono text-[10px]">
            <CalendarClock className="w-3 h-3" />
            {formattedDate}
          </span>
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => onViewDetails(scheme.id)}
            className="flex-1 inline-flex items-center justify-center gap-1.5 bg-forest hover:bg-forest-deep text-white font-bold text-xs py-2.5 px-3 rounded-xl shadow-xs transition-colors cursor-pointer"
          >
            <span>View Eligibility &amp; Apply Steps</span>
            <ChevronRight className="w-3.5 h-3.5" />
          </button>

          {scheme.applicationUrl && (
            <a
              href={scheme.applicationUrl}
              target="_blank"
              rel="noopener noreferrer"
              title="Open Official Portal"
              className="inline-flex items-center justify-center p-2.5 rounded-xl bg-[#F8FAF7] hover:bg-forest-lightSage border border-emerald-900/10 text-forest transition-colors"
            >
              <ExternalLink className="w-4 h-4" />
            </a>
          )}
        </div>
      </div>
    </div>
  );
};
