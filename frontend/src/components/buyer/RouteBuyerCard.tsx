import React from 'react';
import {
  ShieldCheck,
  MapPin,
  Clock,
  Phone,
  MessageCircle,
  Calculator,
  ArrowUpRight,
} from 'lucide-react';
import { CommodityIcon } from '../ui/CommodityIcon';
import type { Buyer, BuyerCommodity } from '../../types/buyer';
import { cn } from '../../utils/cn';

interface RouteBuyerCardProps {
  buyer: Buyer;
  selectedCommodityName?: string;
  mandiBenchmarkPrice?: number;
  onOpenAudit: (buyer: Buyer) => void;
}

export const RouteBuyerCard: React.FC<RouteBuyerCardProps> = ({
  buyer,
  selectedCommodityName = 'Tomato',
  mandiBenchmarkPrice = 22.0,
  onOpenAudit,
}) => {
  const comm: BuyerCommodity | undefined =
    buyer.commodities.find(
      (c) =>
        c.commodityName.toLowerCase() === selectedCommodityName.toLowerCase() ||
        c.normalizedName.toLowerCase() === selectedCommodityName.toLowerCase()
    ) || buyer.commodities[0];

  const quotedPrice = comm?.quotedPricePerKg || 27.5;
  const benchmark = comm?.mandiPriceBenchmarkPerKg || mandiBenchmarkPrice;
  const premium = quotedPrice - benchmark;
  const premiumPercent = benchmark > 0 ? (premium / benchmark) * 100 : 0;
  const capacityKg = comm?.buyingCapacityKg || 200;

  const getBuyerTypeLabel = (type: string) => {
    switch (type) {
      case 'HIGHWAY_DHABA':
      case 'RESTAURANT_DHABA':
        return 'Highway Dhaba & Eatery';
      case 'COMMERCIAL_KITCHEN':
        return 'Cloud Kitchen / Restaurant';
      case 'BULK_CATERER':
        return 'Bulk Wedding & Event Caterer';
      case 'COMMUNITY_COLLECTIVE':
        return 'Apartment Community Collective';
      case 'AGRO_PROCESSOR':
        return 'Agro-Processing Unit';
      case 'RESTAURANT_CHAIN':
        return 'Restaurant Chain';
      default:
        return 'Commercial Bulk Buyer';
    }
  };

  const stageBadgeStyle = () => {
    switch (buyer.stage) {
      case 'ORIGIN':
        return 'bg-emerald-50 text-emerald-800 border-emerald-200';
      case 'EN_ROUTE':
        return 'bg-amber-50 text-amber-800 border-amber-200';
      case 'DESTINATION':
        return 'bg-blue-50 text-blue-800 border-blue-200';
      default:
        return 'bg-stone-50 text-stone-700 border-stone-200';
    }
  };

  const getStageTitle = () => {
    switch (buyer.stage) {
      case 'ORIGIN':
        return 'Origin Hub';
      case 'EN_ROUTE':
        return 'En-Route Stop';
      case 'DESTINATION':
        return 'Destination Hub';
      default:
        return 'Commercial Point';
    }
  };

  const handleWhatsAppClick = () => {
    const rawPhone = buyer.phoneNumber.replace(/[^0-9]/g, '');
    const phone = rawPhone.startsWith('91') ? rawPhone : `91${rawPhone}`;
    const text = encodeURIComponent(
      `Hello ${buyer.name}, I found your listing on MandiWise for ${selectedCommodityName}. I have a lot in transit and can drop off ${capacityKg} kg at ₹${quotedPrice}/kg. Please confirm your receiving slot.`
    );
    window.open(`https://wa.me/${phone}?text=${text}`, '_blank');
  };

  return (
    <div className="bg-white border border-emerald-900/10 hover:border-forest/40 rounded-2xl p-5 shadow-sm hover:shadow-md transition-all flex flex-col justify-between">
      <div>
        {/* Top Badges */}
        <div className="flex flex-wrap items-center justify-between gap-2 mb-3">
          <div className="flex items-center gap-1.5 flex-wrap">
            <span
              className={cn(
                'text-[11px] font-bold uppercase tracking-wider px-2.5 py-0.5 rounded-full border',
                stageBadgeStyle()
              )}
            >
              {getStageTitle()}
            </span>
            <span className="text-[11px] font-medium text-surface-muted bg-[#F8FAF7] border border-emerald-900/10 px-2 py-0.5 rounded-md">
              {getBuyerTypeLabel(buyer.buyerType)}
            </span>
          </div>

          {buyer.verificationStatus === 'VERIFIED' && (
            <div
              className="flex items-center gap-1 text-[11px] font-bold text-forest bg-forest-lightSage/60 border border-forest-sage px-2 py-0.5 rounded-full"
              title={buyer.verificationBadgeReason || 'Verified APMC / FSSAI Trade Registered'}
            >
              <ShieldCheck className="w-3.5 h-3.5 text-forest" />
              <span>Verified Buyer</span>
            </div>
          )}
        </div>

        {/* Buyer Title & Waypoint */}
        <div className="mb-4">
          <h3 className="text-base font-bold text-surface-darkCharcoal group-hover:text-forest transition-colors">
            {buyer.name}
          </h3>
          <div className="flex items-start gap-1.5 text-xs text-surface-muted mt-1">
            <MapPin className="w-3.5 h-3.5 text-forest mt-0.5 shrink-0" />
            <span>
              {buyer.waypointLandmark ? (
                <strong className="text-surface-darkCharcoal font-semibold">
                  {buyer.waypointLandmark} —{' '}
                </strong>
              ) : null}
              {buyer.district} ({buyer.distanceFromOriginKm ? `${buyer.distanceFromOriginKm} km from farm` : 'En-route'})
            </span>
          </div>
          {buyer.operatingHours && (
            <div className="flex items-center gap-1.5 text-[11px] text-surface-muted mt-1">
              <Clock className="w-3 h-3 text-surface-muted" />
              <span>Hours: {buyer.operatingHours}</span>
            </div>
          )}
        </div>

        {/* Quoted Price Highlight Box */}
        <div className="bg-[#F8FAF7] border border-emerald-900/10 rounded-xl p-3.5 mb-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <CommodityIcon commodity={selectedCommodityName} size={20} />
              <div>
                <span className="text-[11px] font-semibold text-surface-muted uppercase tracking-wider block">
                  Offered Direct Rate
                </span>
                <div className="flex items-baseline gap-1.5">
                  <span className="text-2xl font-black text-forest font-mono">
                    ₹{quotedPrice.toFixed(2)}
                  </span>
                  <span className="text-xs text-surface-muted">/ kg</span>
                </div>
              </div>
            </div>

            {/* Price Premium Pill */}
            <div className="text-right">
              <span className="inline-flex items-center gap-1 bg-forest text-white font-bold text-xs px-2.5 py-1 rounded-full shadow-xs">
                <ArrowUpRight className="w-3.5 h-3.5" />
                +₹{premium.toFixed(2)}/kg
              </span>
              <div className="text-[10px] text-forest font-semibold mt-0.5">
                +{premiumPercent.toFixed(1)}% vs Mandi (₹{benchmark}/kg)
              </div>
            </div>
          </div>

          {/* Realistic Partial Allocation Note */}
          <div className="mt-2.5 pt-2 border-t border-emerald-900/10 flex items-center justify-between text-[11px] text-surface-charcoal">
            <span>Daily Intake Capacity:</span>
            <span className="font-bold text-forest">
              {capacityKg} kg partial lot
            </span>
          </div>
        </div>

        {/* Requirements & Capacity Chips */}
        <div className="grid grid-cols-2 gap-2 text-xs mb-4">
          <div className="bg-[#F8FAF7] p-2 rounded-xl border border-emerald-900/10">
            <span className="text-[10px] font-semibold text-surface-muted block uppercase">
              Drop-off Lot
            </span>
            <span className="font-bold text-surface-darkCharcoal">
              {capacityKg} kg
            </span>
          </div>
          <div className="bg-[#F8FAF7] p-2 rounded-xl border border-emerald-900/10">
            <span className="text-[10px] font-semibold text-surface-muted block uppercase">
              Accepts Quality
            </span>
            <span className="font-bold text-forest">
              {comm?.minGradeAccepted || 'Grade B'} or Higher
            </span>
          </div>
        </div>
      </div>

      {/* Action Footer */}
      <div className="space-y-2 pt-2 border-t border-emerald-900/10">
        <button
          onClick={() => onOpenAudit(buyer)}
          className="w-full flex items-center justify-center gap-2 bg-forest hover:bg-forest-deep active:scale-[0.99] text-white font-bold py-2.5 px-4 rounded-xl shadow-xs transition-all text-xs cursor-pointer"
        >
          <Calculator className="w-4 h-4 text-emerald-200" />
          <span>Audit Split-Lot Deal & Compare</span>
        </button>

        <div className="grid grid-cols-2 gap-2">
          <button
            onClick={handleWhatsAppClick}
            className="flex items-center justify-center gap-1.5 bg-forest-lightSage hover:bg-forest-lightSage/70 text-forest font-bold py-2 px-3 rounded-xl border border-forest-sage text-xs transition-colors cursor-pointer"
          >
            <MessageCircle className="w-3.5 h-3.5 text-forest" />
            <span>WhatsApp</span>
          </button>

          <a
            href={`tel:${buyer.phoneNumber}`}
            className="flex items-center justify-center gap-1.5 bg-white hover:bg-stone-50 text-surface-darkCharcoal font-semibold py-2 px-3 rounded-xl border border-emerald-900/10 text-xs transition-colors cursor-pointer"
          >
            <Phone className="w-3.5 h-3.5 text-surface-muted" />
            <span>Call Buyer</span>
          </a>
        </div>
      </div>
    </div>
  );
};
