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
  // Find matching commodity or first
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

  // Format buyer type label
  const getBuyerTypeLabel = (type: string) => {
    switch (type) {
      case 'HIGHWAY_DHABA':
        return 'Highway Dhaba & Eatery';
      case 'COMMERCIAL_KITCHEN':
        return 'Cloud Kitchen / Restaurant';
      case 'BULK_CATERER':
        return 'Bulk Wedding & Event Caterer';
      case 'COMMUNITY_COLLECTIVE':
        return 'Apartment Community Collective';
      case 'AGRO_PROCESSOR':
        return 'Direct Agro-Processing Unit';
      case 'RESTAURANT_CHAIN':
        return 'Multi-Outlet Restaurant Chain';
      default:
        return 'Commercial Bulk Buyer';
    }
  };

  const stageBadgeStyle = () => {
    switch (buyer.stage) {
      case 'ORIGIN':
        return 'bg-emerald-50 dark:bg-emerald-950/60 text-emerald-800 dark:text-emerald-300 border-emerald-200 dark:border-emerald-800';
      case 'EN_ROUTE':
        return 'bg-amber-50 dark:bg-amber-950/60 text-amber-800 dark:text-amber-300 border-amber-200 dark:border-amber-800';
      case 'DESTINATION':
        return 'bg-indigo-50 dark:bg-indigo-950/60 text-indigo-800 dark:text-indigo-300 border-indigo-200 dark:border-indigo-800';
      default:
        return 'bg-stone-100 dark:bg-stone-800 text-stone-700 dark:text-stone-300 border-stone-200 dark:border-stone-700';
    }
  };

  const getStageTitle = () => {
    switch (buyer.stage) {
      case 'ORIGIN':
        return 'Origin Collection Point';
      case 'EN_ROUTE':
        return 'En-Route Highway Stop';
      case 'DESTINATION':
        return 'Destination Hub';
      default:
        return 'Commercial Depot';
    }
  };

  const handleWhatsAppClick = () => {
    const rawPhone = buyer.phoneNumber.replace(/[^0-9]/g, '');
    const phone = rawPhone.startsWith('91') ? rawPhone : `91${rawPhone}`;
    const text = encodeURIComponent(
      `Hello ${buyer.name}, I found your listing on MandiWise for ${selectedCommodityName}. I have fresh produce available and would like to confirm your quoted price of ₹${quotedPrice}/kg. Please let me know your delivery slot.`
    );
    window.open(`https://wa.me/${phone}?text=${text}`, '_blank');
  };

  return (
    <div className="bg-white dark:bg-stone-900 border border-stone-200 dark:border-stone-800 hover:border-emerald-400 dark:hover:border-emerald-600 rounded-2xl p-5 shadow-sm hover:shadow-md transition-all flex flex-col justify-between">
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
            <span className="text-[11px] font-medium text-stone-500 dark:text-stone-400 bg-stone-100 dark:bg-stone-800 px-2 py-0.5 rounded-md">
              {getBuyerTypeLabel(buyer.buyerType)}
            </span>
          </div>

          {buyer.verificationStatus === 'VERIFIED' && (
            <div
              className="flex items-center gap-1 text-[11px] font-bold text-emerald-700 dark:text-emerald-400 bg-emerald-50 dark:bg-emerald-950/60 border border-emerald-200/60 dark:border-emerald-800/60 px-2 py-0.5 rounded-full"
              title={buyer.verificationBadgeReason || 'Verified APMC / FSSAI Trade Registered'}
            >
              <ShieldCheck className="w-3.5 h-3.5 text-emerald-600 dark:text-emerald-400" />
              <span>Verified Buyer</span>
            </div>
          )}
        </div>

        {/* Buyer Title & Waypoint */}
        <div className="mb-4">
          <h3 className="text-lg font-bold text-stone-900 dark:text-stone-100 group-hover:text-emerald-600 transition-colors">
            {buyer.name}
          </h3>
          <div className="flex items-start gap-1.5 text-xs text-stone-600 dark:text-stone-400 mt-1">
            <MapPin className="w-3.5 h-3.5 text-stone-400 mt-0.5 shrink-0" />
            <span>
              {buyer.waypointLandmark ? (
                <strong className="text-stone-800 dark:text-stone-200">
                  {buyer.waypointLandmark} —{' '}
                </strong>
              ) : null}
              {buyer.district}, {buyer.highwayCorridor ? `${buyer.highwayCorridor} Corridor` : ''} (
              {buyer.distanceFromOriginKm ? `${buyer.distanceFromOriginKm} km from origin` : 'En-route'}
              )
            </span>
          </div>
          {buyer.operatingHours && (
            <div className="flex items-center gap-1.5 text-[11px] text-stone-500 dark:text-stone-400 mt-1">
              <Clock className="w-3 h-3 text-stone-400" />
              <span>Receiving Hours: {buyer.operatingHours}</span>
            </div>
          )}
        </div>

        {/* Quoted Price Highlight Box */}
        <div className="bg-gradient-to-r from-emerald-50 via-emerald-50/50 to-stone-50 dark:from-emerald-950/40 dark:via-emerald-950/20 dark:to-stone-800/40 border border-emerald-200/60 dark:border-emerald-800/50 rounded-xl p-3.5 mb-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <CommodityIcon commodity={selectedCommodityName} size={20} />
              <div>
                <span className="text-[11px] font-semibold text-stone-500 dark:text-stone-400 uppercase tracking-wider block">
                  Offered Direct Rate
                </span>
                <div className="flex items-baseline gap-1.5">
                  <span className="text-2xl font-black text-emerald-700 dark:text-emerald-300">
                    ₹{quotedPrice.toFixed(2)}
                  </span>
                  <span className="text-xs text-stone-500 dark:text-stone-400">/ kg</span>
                </div>
              </div>
            </div>

            {/* Price Premium Pill */}
            <div className="text-right">
              <span className="inline-flex items-center gap-1 bg-emerald-600 text-white font-bold text-xs px-2.5 py-1 rounded-full shadow-sm">
                <ArrowUpRight className="w-3.5 h-3.5" />
                +₹{premium.toFixed(2)}/kg
              </span>
              <div className="text-[10px] text-emerald-800 dark:text-emerald-400 font-semibold mt-0.5">
                +{premiumPercent.toFixed(1)}% vs Mandi (₹{benchmark}/kg)
              </div>
            </div>
          </div>

          {/* Win-win wholesale reference */}
          {comm?.retailMarketPricePerKg && (
            <div className="mt-2.5 pt-2 border-t border-emerald-200/40 dark:border-emerald-800/40 flex items-center justify-between text-[11px] text-stone-600 dark:text-stone-400">
              <span>City Retail/Wholesale: ₹{comm.retailMarketPricePerKg}/kg</span>
              <span className="text-emerald-700 dark:text-emerald-400 font-medium">
                Win-Win: Buyer saves ₹{(comm.retailMarketPricePerKg - quotedPrice).toFixed(2)}/kg
              </span>
            </div>
          )}
        </div>

        {/* Requirements & Capacity Chips */}
        <div className="grid grid-cols-2 gap-2 text-xs mb-4">
          <div className="bg-stone-50 dark:bg-stone-800/60 p-2 rounded-lg border border-stone-200/70 dark:border-stone-700/60">
            <span className="text-[10px] font-semibold text-stone-500 dark:text-stone-400 block uppercase">
              Buying Capacity
            </span>
            <span className="font-bold text-stone-800 dark:text-stone-200">
              {comm?.buyingCapacityKg ? `${comm.buyingCapacityKg.toLocaleString()} kg` : '1,000+ kg'}
            </span>
          </div>
          <div className="bg-stone-50 dark:bg-stone-800/60 p-2 rounded-lg border border-stone-200/70 dark:border-stone-700/60">
            <span className="text-[10px] font-semibold text-stone-500 dark:text-stone-400 block uppercase">
              Min Quality Standard
            </span>
            <span className="font-bold text-emerald-700 dark:text-emerald-400">
              {comm?.minGradeAccepted || 'Grade B'} or Higher
            </span>
          </div>
        </div>
      </div>

      {/* Action Footer */}
      <div className="space-y-2 pt-2 border-t border-stone-100 dark:border-stone-800">
        <button
          onClick={() => onOpenAudit(buyer)}
          className="w-full flex items-center justify-center gap-2 bg-emerald-600 hover:bg-emerald-700 active:bg-emerald-800 text-white font-bold py-2.5 px-4 rounded-xl shadow-sm transition-colors text-sm"
        >
          <Calculator className="w-4 h-4" />
          <span>Audit Deal & Compare Profit</span>
        </button>

        <div className="grid grid-cols-2 gap-2">
          <button
            onClick={handleWhatsAppClick}
            className="flex items-center justify-center gap-1.5 bg-emerald-50 hover:bg-emerald-100 dark:bg-emerald-950/60 dark:hover:bg-emerald-900/60 text-emerald-800 dark:text-emerald-300 font-semibold py-2 px-3 rounded-xl border border-emerald-200 dark:border-emerald-800 text-xs transition-colors"
          >
            <MessageCircle className="w-3.5 h-3.5 text-emerald-600 dark:text-emerald-400" />
            <span>WhatsApp</span>
          </button>

          <a
            href={`tel:${buyer.phoneNumber}`}
            className="flex items-center justify-center gap-1.5 bg-stone-100 hover:bg-stone-200 dark:bg-stone-800 dark:hover:bg-stone-700 text-stone-800 dark:text-stone-200 font-semibold py-2 px-3 rounded-xl border border-stone-200 dark:border-stone-700 text-xs transition-colors"
          >
            <Phone className="w-3.5 h-3.5 text-stone-600 dark:text-stone-400" />
            <span>Call Buyer</span>
          </a>
        </div>
      </div>
    </div>
  );
};
