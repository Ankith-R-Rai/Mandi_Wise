import React from 'react';
import { Truck, Camera, ArrowRight, Calculator, ScanLine } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import type { QualityAssessmentLogItem, RecommendationLogItem } from '../../types/dashboard';
import { CommodityIcon } from '../ui/CommodityIcon';
import { Badge } from '../ui/Badge';
import { EmptyState } from '../ui/EmptyState';

interface ActivityHistoryPanelProps {
  recommendations: RecommendationLogItem[];
  qualityChecks: QualityAssessmentLogItem[];
  activeDistrict: string | null;
}

const formatInr = (val: number) =>
  new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0,
  }).format(val);

export const ActivityHistoryPanel: React.FC<ActivityHistoryPanelProps> = ({
  recommendations,
  qualityChecks,
  activeDistrict,
}) => {
  const navigate = useNavigate();

  return (
    <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
      {/* Recent Mandi Recommendations */}
      <div className="bg-white border border-emerald-900/10 rounded-3xl p-5 sm:p-6 shadow-xs space-y-4">
        <div className="flex items-center justify-between gap-2 pb-3 border-b border-emerald-900/10">
          <div className="flex items-center gap-2.5">
            <div className="p-2 rounded-xl bg-forest-lightSage text-forest border border-forest-sage">
              <Calculator className="w-4 h-4" />
            </div>
            <div>
              <h3 className="text-base font-extrabold text-surface-darkCharcoal">
                Recent Mandi Comparisons
              </h3>
              <p className="text-xs text-surface-muted">Saved automatically from your calculations</p>
            </div>
          </div>
          <button
            type="button"
            onClick={() =>
              navigate(
                activeDistrict
                  ? `/recommendations?district=${encodeURIComponent(activeDistrict)}`
                  : '/recommendations'
              )
            }
            className="text-xs font-bold text-forest hover:underline inline-flex items-center gap-1 cursor-pointer"
          >
            <span>New Run</span>
            <ArrowRight className="w-3.5 h-3.5" />
          </button>
        </div>

        {recommendations.length === 0 ? (
          <EmptyState
            icon={<Truck className="w-6 h-6" />}
            title="No Saved Mandi Runs Yet"
            description="Compare mandis for your next harvest to record expected net earnings and transport breakdowns here."
            action={
              <button
                type="button"
                onClick={() =>
                  navigate(
                    activeDistrict
                      ? `/recommendations?district=${encodeURIComponent(activeDistrict)}`
                      : '/recommendations'
                  )
                }
                className="px-4 py-2 rounded-xl bg-forest text-white text-xs font-bold hover:bg-forest-deep cursor-pointer"
              >
                Compare Mandis Now
              </button>
            }
          />
        ) : (
          <div className="space-y-2.5">
            {recommendations.map((rec) => (
              <button
                key={rec.id}
                type="button"
                onClick={() =>
                  navigate(
                    `/recommendations?commodity=${encodeURIComponent(rec.commodityName)}&district=${encodeURIComponent(rec.originDistrict)}`
                  )
                }
                className="w-full text-left p-3.5 rounded-2xl bg-[#F8FAF7] hover:bg-forest-lightSage/45 border border-emerald-900/10 flex items-center justify-between gap-3 transition-colors cursor-pointer"
              >
                <div className="flex items-center gap-3 min-w-0">
                  <CommodityIcon commodity={rec.commodityName} size={22} />
                  <div className="min-w-0">
                    <p className="text-xs font-extrabold text-surface-darkCharcoal truncate">
                      {rec.commodityName} ({rec.quantityKg.toLocaleString('en-IN')} kg) &rarr; {rec.recommendedMarketName}
                    </p>
                    <p className="text-[11px] text-surface-muted truncate">
                      From {rec.originDistrict} | Modal {formatInr(rec.modalPricePerQuintal)}/q | Transport {formatInr(rec.transportCost)}
                    </p>
                  </div>
                </div>
                <div className="text-right shrink-0">
                  <p className="text-xs font-extrabold text-forest">{formatInr(rec.estimatedNetEarnings)}</p>
                  <p className="text-[10px] text-surface-muted">
                    {new Date(rec.createdAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'short' })}
                  </p>
                </div>
              </button>
            ))}
          </div>
        )}
      </div>

      {/* Recent AgriVision Quality Checks */}
      <div className="bg-white border border-emerald-900/10 rounded-3xl p-5 sm:p-6 shadow-xs space-y-4">
        <div className="flex items-center justify-between gap-2 pb-3 border-b border-emerald-900/10">
          <div className="flex items-center gap-2.5">
            <div className="p-2 rounded-xl bg-forest-lightSage text-forest border border-forest-sage">
              <ScanLine className="w-4 h-4" />
            </div>
            <div>
              <h3 className="text-base font-extrabold text-surface-darkCharcoal">
                Recent AgriVision Scans
              </h3>
              <p className="text-xs text-surface-muted">Saved visual grade estimates for your produce</p>
            </div>
          </div>
          <button
            type="button"
            onClick={() => navigate('/quality-assessment')}
            className="text-xs font-bold text-forest hover:underline inline-flex items-center gap-1 cursor-pointer"
          >
            <span>New Scan</span>
            <ArrowRight className="w-3.5 h-3.5" />
          </button>
        </div>

        {qualityChecks.length === 0 ? (
          <EmptyState
            icon={<Camera className="w-6 h-6" />}
            title="No Saved Quality Scans Yet"
            description="Upload a photo in AgriVision Quality to log grade, ripeness, and defect summaries for your produce batches."
            action={
              <button
                type="button"
                onClick={() => navigate('/quality-assessment')}
                className="px-4 py-2 rounded-xl bg-forest text-white text-xs font-bold hover:bg-forest-deep cursor-pointer"
              >
                Assess Produce Quality
              </button>
            }
          />
        ) : (
          <div className="space-y-2.5">
            {qualityChecks.map((qa) => (
              <div
                key={qa.id}
                className="p-3.5 rounded-2xl bg-[#F8FAF7] border border-emerald-900/10 flex items-center justify-between gap-3"
              >
                <div className="min-w-0 space-y-0.5">
                  <div className="flex items-center gap-2">
                    <p className="text-xs font-extrabold text-surface-darkCharcoal">{qa.vegetableType}</p>
                    <Badge
                      variant={
                        qa.estimatedGrade.toUpperCase().includes('GRADE A')
                          ? 'fresh'
                          : qa.estimatedGrade.toUpperCase().includes('GRADE B')
                          ? 'acceptable'
                          : 'neutral'
                      }
                      size="sm"
                    >
                      {qa.estimatedGrade}
                    </Badge>
                  </div>
                  <p className="text-[11px] text-surface-muted truncate">
                    {qa.colorClassification ? `${qa.colorClassification} | ` : ''}
                    {qa.defectSummary || 'Visual check recorded'}
                  </p>
                </div>
                <div className="text-right shrink-0">
                  {qa.confidenceScore !== null && (
                    <p className="text-xs font-bold text-forest">
                      {Math.round(qa.confidenceScore * 100)}% conf.
                    </p>
                  )}
                  <p className="text-[10px] text-surface-muted">
                    {new Date(qa.createdAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'short' })}
                  </p>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
