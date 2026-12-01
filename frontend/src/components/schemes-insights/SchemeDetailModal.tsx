import React, { useEffect, useState } from 'react';
import { createPortal } from 'react-dom';
import {
  X,
  Landmark,
  ExternalLink,
  CheckCircle2,
  AlertTriangle,
  FileText,
  ListChecks,
  ShieldAlert,
  Loader2,
  XCircle,
} from 'lucide-react';
import type { FarmContextState, SchemeDetail } from '../../types/schemesInsights';
import { schemesInsightsService } from '../../services/schemesInsightsService';
import { Badge } from '../ui/Badge';

interface SchemeDetailModalProps {
  schemeId: string | null;
  context: FarmContextState;
  onClose: () => void;
}

export const SchemeDetailModal: React.FC<SchemeDetailModalProps> = ({
  schemeId,
  context,
  onClose,
}) => {
  const [detail, setDetail] = useState<SchemeDetail | null>(null);
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!schemeId) {
      setDetail(null);
      return;
    }
    let cancelled = false;
    setLoading(true);
    setError(null);

    schemesInsightsService
      .getSchemeById(schemeId, context)
      .then((res) => {
        if (!cancelled) {
          setDetail(res);
          setLoading(false);
        }
      })
      .catch((err: any) => {
        if (!cancelled) {
          setError(err.message || 'Unable to load scheme details.');
          setLoading(false);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [schemeId, context]);

  useEffect(() => {
    if (!schemeId) return;
    const handleKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', handleKey);
    return () => window.removeEventListener('keydown', handleKey);
  }, [schemeId, onClose]);

  if (!schemeId) return null;

  return createPortal(
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 backdrop-blur-sm animate-fade-in"
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="relative w-full max-w-3xl bg-white border border-emerald-900/15 rounded-3xl shadow-2xl overflow-hidden flex flex-col max-h-[92vh] text-surface-charcoal">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-5 border-b border-emerald-900/10 bg-[#F5F9F6]">
          <div className="flex items-center gap-3">
            <div className="p-2.5 rounded-2xl bg-forest-lightSage text-forest border border-forest-sage">
              <Landmark className="w-5 h-5" />
            </div>
            <div>
              <span className="text-[11px] font-bold uppercase tracking-wider text-forest block">
                Official Scheme Breakdown &amp; Application Checklist
              </span>
              <h3 className="text-base sm:text-lg font-extrabold text-surface-darkCharcoal">
                {detail ? detail.name : 'Loading scheme details...'}
              </h3>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="p-2 text-surface-muted hover:text-surface-darkCharcoal hover:bg-forest-lightSage/50 rounded-xl transition-colors cursor-pointer"
            aria-label="Close scheme details"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Body */}
        <div className="p-6 overflow-y-auto space-y-5">
          {loading ? (
            <div className="py-12 flex flex-col items-center justify-center gap-2 text-surface-muted text-sm">
              <Loader2 className="w-6 h-6 animate-spin text-forest" />
              <span>Evaluating official eligibility rules...</span>
            </div>
          ) : error ? (
            <div className="p-4 rounded-2xl bg-red-50 border border-red-200 text-red-800 text-xs">
              {error}
            </div>
          ) : detail ? (
            <>
              {/* Overview & Source Strip */}
              <div className="flex flex-wrap items-center justify-between gap-2 p-4 rounded-2xl bg-[#F8FAF7] border border-emerald-900/10">
                <div className="space-y-0.5">
                  <span className="text-[10px] font-bold uppercase tracking-wider text-surface-muted block">
                    Administering Authority &amp; Deadline
                  </span>
                  <div className="text-xs font-bold text-surface-darkCharcoal">
                    {detail.administeringDepartment}
                  </div>
                  <div className="text-[11px] text-surface-muted">
                    Deadline: {detail.deadlineText || 'Check official circular'}
                  </div>
                </div>

                <div className="text-right space-y-1">
                  <Badge variant={detail.outdated ? 'warning' : 'fresh'} size="sm">
                    Status: {detail.schemeStatus}
                  </Badge>
                  <div className="text-[11px] text-surface-muted font-mono">
                    Verified:{' '}
                    {new Date(detail.lastVerifiedAt).toLocaleDateString('en-IN', {
                      day: '2-digit',
                      month: 'short',
                      year: 'numeric',
                    })}
                  </div>
                </div>
              </div>

              {/* Description & Benefits */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="p-4 rounded-2xl bg-white border border-emerald-900/10 space-y-1.5">
                  <span className="text-[11px] font-bold uppercase tracking-wider text-surface-muted block">
                    Scheme Overview
                  </span>
                  <p className="text-xs text-surface-charcoal leading-relaxed">
                    {detail.description}
                  </p>
                </div>

                <div className="p-4 rounded-2xl bg-forest-lightSage/35 border border-forest-sage space-y-1.5">
                  <span className="text-[11px] font-bold uppercase tracking-wider text-forest block">
                    Benefits Summary
                  </span>
                  <p className="text-xs font-semibold text-surface-darkCharcoal leading-relaxed">
                    {detail.benefitsSummary}
                  </p>
                </div>
              </div>

              {/* Eligibility Match Breakdown */}
              <div className="p-4 rounded-2xl bg-[#F8FAF7] border border-emerald-900/10 space-y-3">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="text-xs font-bold uppercase tracking-wider text-surface-darkCharcoal">
                    Potential Eligibility Assessment
                  </span>
                  <span className="text-xs font-bold text-forest bg-white px-2.5 py-1 rounded-full border border-emerald-900/10">
                    {detail.eligibilityMatch.replace(/_/g, ' ')}
                  </span>
                </div>

                <p className="text-xs text-surface-charcoal">{detail.eligibilitySummary}</p>

                {detail.matchReasons.length > 0 && (
                  <ul className="space-y-1">
                    {detail.matchReasons.map((reason, idx) => (
                      <li key={idx} className="flex items-start gap-2 text-xs text-emerald-800">
                        <CheckCircle2 className="w-3.5 h-3.5 text-forest shrink-0 mt-0.5" />
                        <span>{reason}</span>
                      </li>
                    ))}
                  </ul>
                )}

                {detail.unmetCriteria.length > 0 && (
                  <ul className="space-y-1">
                    {detail.unmetCriteria.map((unmet, idx) => (
                      <li key={idx} className="flex items-start gap-2 text-xs text-red-800">
                        <XCircle className="w-3.5 h-3.5 text-semantic-error shrink-0 mt-0.5" />
                        <span>{unmet}</span>
                      </li>
                    ))}
                  </ul>
                )}

                {detail.missingContextFields.length > 0 && (
                  <div className="flex items-start gap-2 text-xs text-amber-800 bg-amber-50 border border-amber-200 p-2.5 rounded-xl">
                    <AlertTriangle className="w-3.5 h-3.5 text-amber-600 shrink-0 mt-0.5" />
                    <span>
                      Missing context fields for exact screening:{' '}
                      <strong>{detail.missingContextFields.join(', ')}</strong>
                    </span>
                  </div>
                )}

                {detail.additionalConditionsToVerify.length > 0 && (
                  <div className="pt-2 border-t border-emerald-900/10">
                    <span className="text-[11px] font-bold uppercase tracking-wider text-surface-muted block mb-1.5">
                      Official Conditions to Verify Before Applying
                    </span>
                    <ul className="space-y-1 text-xs text-surface-charcoal list-disc pl-4">
                      {detail.additionalConditionsToVerify.map((cond, idx) => (
                        <li key={idx}>{cond}</li>
                      ))}
                    </ul>
                  </div>
                )}
              </div>

              {/* Required Documents & Application Steps */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="p-4 rounded-2xl bg-white border border-emerald-900/10 space-y-2">
                  <div className="flex items-center gap-1.5 text-xs font-bold text-surface-darkCharcoal">
                    <FileText className="w-4 h-4 text-forest" />
                    <span>Required Documents</span>
                  </div>
                  <ul className="space-y-1.5 text-xs text-surface-charcoal list-disc pl-4">
                    {detail.requiredDocuments.map((doc, idx) => (
                      <li key={idx}>{doc}</li>
                    ))}
                  </ul>
                </div>

                <div className="p-4 rounded-2xl bg-white border border-emerald-900/10 space-y-2">
                  <div className="flex items-center gap-1.5 text-xs font-bold text-surface-darkCharcoal">
                    <ListChecks className="w-4 h-4 text-forest" />
                    <span>Application Steps</span>
                  </div>
                  <ul className="space-y-1.5 text-xs text-surface-charcoal">
                    {detail.applicationSteps.map((step, idx) => (
                      <li key={idx}>{step}</li>
                    ))}
                  </ul>
                </div>
              </div>

              {/* Mandatory Non-Approval Disclaimer */}
              <div className="flex items-start gap-2.5 p-3.5 rounded-2xl bg-amber-50/70 border border-amber-200 text-xs text-amber-900">
                <ShieldAlert className="w-4 h-4 text-amber-700 shrink-0 mt-0.5" />
                <div>
                  <strong>Statutory Notice:</strong> {detail.advisoryDisclaimer} Source:{' '}
                  <span className="font-semibold">{detail.officialSourceLabel}</span>.
                </div>
              </div>
            </>
          ) : null}
        </div>

        {/* Footer */}
        <div className="flex flex-wrap items-center justify-between gap-3 px-6 py-4 border-t border-emerald-900/10 bg-[#F5F9F6]">
          <button
            type="button"
            onClick={onClose}
            className="px-4 py-2 text-xs font-bold text-surface-muted hover:text-surface-darkCharcoal cursor-pointer"
          >
            Close
          </button>

          {detail?.applicationUrl && (
            <a
              href={detail.applicationUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="inline-flex items-center gap-1.5 bg-forest hover:bg-forest-deep text-white font-bold text-xs px-5 py-2.5 rounded-xl shadow-xs transition-colors"
            >
              <span>Open Official Government Portal</span>
              <ExternalLink className="w-3.5 h-3.5" />
            </a>
          )}
        </div>
      </div>
    </div>,
    document.body
  );
};
