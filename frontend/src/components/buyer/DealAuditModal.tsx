import React, { useState, useEffect } from 'react';
import { createPortal } from 'react-dom';
import {
  X,
  Calculator,
  Truck,
  ShieldCheck,
  Sparkles,
  TrendingUp,
  Percent,
  MessageCircle,
  CheckCircle2,
  Loader2,
} from 'lucide-react';
import type { Buyer, DealAuditResponse } from '../../types/buyer';
import { buyerService } from '../../services/buyerService';
import { CommodityIcon } from '../ui/CommodityIcon';

interface DealAuditModalProps {
  buyer: Buyer | null;
  commodityName: string;
  quantityKg: number;
  originDistrict: string;
  destinationDistrict: string;
  onClose: () => void;
}

export const DealAuditModal: React.FC<DealAuditModalProps> = ({
  buyer,
  commodityName,
  quantityKg,
  originDistrict,
  destinationDistrict,
  onClose,
}) => {
  if (!buyer) return null;

  const matchedComm =
    buyer.commodities.find(
      (c) =>
        c.commodityName.toLowerCase() === commodityName.toLowerCase() ||
        c.normalizedName.toLowerCase() === commodityName.toLowerCase()
    ) || buyer.commodities[0];

  const initialQuoted = matchedComm?.quotedPricePerKg || 27.5;
  const benchmarkMandi = matchedComm?.mandiPriceBenchmarkPerKg || 22.0;
  const retailCap = matchedComm?.retailMarketPricePerKg || benchmarkMandi + 14.0;

  const [negotiatedPrice, setNegotiatedPrice] = useState<number>(initialQuoted);
  const [audit, setAudit] = useState<DealAuditResponse | null>(null);
  const [loading, setLoading] = useState<boolean>(true);

  // Trigger audit calculation whenever negotiated price changes
  useEffect(() => {
    let isCancelled = false;
    setLoading(true);

    buyerService
      .calculateDealAudit({
        buyerId: buyer.id,
        commodityName,
        quantityKg,
        originDistrict,
        destinationDistrict,
        negotiatedPricePerKg: negotiatedPrice,
        transportRatePerKm: 4.5,
      })
      .then((res) => {
        if (!isCancelled) {
          setAudit(res);
          setLoading(false);
        }
      })
      .catch((err) => {
        if (!isCancelled) {
          console.error('Failed to calculate audit:', err);
          setLoading(false);
        }
      });

    return () => {
      isCancelled = true;
    };
  }, [buyer.id, commodityName, quantityKg, originDistrict, destinationDistrict, negotiatedPrice]);

  const handleWhatsAppConfirm = () => {
    if (!audit) return;
    const rawPhone = buyer.phoneNumber.replace(/[^0-9]/g, '');
    const phone = rawPhone.startsWith('91') ? rawPhone : `91${rawPhone}`;
    const text = encodeURIComponent(
      `Hello ${buyer.name}, I reviewed your MandiWise listing for ${commodityName}. I propose a direct en-route delivery of ${quantityKg} kg at ₹${negotiatedPrice.toFixed(2)}/kg. Gross Total: ₹${audit.directGrossRevenue.toLocaleString('en-IN')}. Please confirm acceptance.`
    );
    window.open(`https://wa.me/${phone}?text=${text}`, '_blank');
  };

  return createPortal(
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-fade-in">
      <div className="relative w-full max-w-4xl bg-white dark:bg-stone-900 border border-stone-200 dark:border-stone-800 rounded-3xl shadow-2xl overflow-hidden flex flex-col max-h-[92vh] text-stone-900 dark:text-stone-100">
        {/* Modal Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-stone-200 dark:border-stone-800 bg-stone-50 dark:bg-stone-950">
          <div className="flex items-center gap-3">
            <div className="p-2.5 rounded-2xl bg-emerald-100 dark:bg-emerald-950/60 text-emerald-800 dark:text-emerald-300 border border-emerald-300/60 dark:border-emerald-800">
              <Calculator className="w-5 h-5" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <span className="text-xs font-bold uppercase tracking-wider text-emerald-700 dark:text-emerald-400">
                  Decision 2: Direct Deal Financial Audit
                </span>
                {buyer.verificationStatus === 'VERIFIED' && (
                  <span className="inline-flex items-center gap-1 text-[10px] font-bold text-emerald-700 dark:text-emerald-300 bg-emerald-100 dark:bg-emerald-900/60 px-2 py-0.5 rounded-full">
                    <ShieldCheck className="w-3 h-3" />
                    Verified
                  </span>
                )}
              </div>
              <h3 className="text-base font-bold text-stone-900 dark:text-stone-100">
                {buyer.name} — En-Route Trade Audit
              </h3>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-2 text-stone-500 hover:text-stone-900 dark:hover:text-stone-100 hover:bg-stone-200 dark:hover:bg-stone-800 rounded-xl transition-colors cursor-pointer"
            aria-label="Close"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Modal Body */}
        <div className="p-6 overflow-y-auto space-y-6">
          {/* Top Info Banner */}
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 p-4 rounded-2xl bg-stone-50 dark:bg-stone-800/60 border border-stone-200 dark:border-stone-700">
            <div>
              <span className="text-[11px] font-bold text-stone-500 dark:text-stone-400 uppercase tracking-wider block">
                Crop & Volume
              </span>
              <div className="flex items-center gap-1.5 mt-0.5">
                <CommodityIcon commodity={commodityName} size={16} />
                <span className="text-sm font-bold text-stone-900 dark:text-stone-100">
                  {quantityKg.toLocaleString()} kg {commodityName}
                </span>
              </div>
            </div>
            <div>
              <span className="text-[11px] font-bold text-stone-500 dark:text-stone-400 uppercase tracking-wider block">
                Transit Corridor
              </span>
              <span className="text-sm font-bold text-stone-900 dark:text-stone-100">
                {originDistrict} → {destinationDistrict}
              </span>
            </div>
            <div>
              <span className="text-[11px] font-bold text-stone-500 dark:text-stone-400 uppercase tracking-wider block">
                Mandi Benchmark
              </span>
              <span className="text-sm font-bold text-amber-600 dark:text-amber-400">
                ₹{benchmarkMandi.toFixed(2)} / kg
              </span>
            </div>
            <div>
              <span className="text-[11px] font-bold text-stone-500 dark:text-stone-400 uppercase tracking-wider block">
                Buyer Quoted Rate
              </span>
              <span className="text-sm font-bold text-emerald-600 dark:text-emerald-400">
                ₹{initialQuoted.toFixed(2)} / kg
              </span>
            </div>
          </div>

          {/* Interactive Negotiation Slider */}
          <div className="p-4 rounded-2xl bg-emerald-50/60 dark:bg-emerald-950/30 border border-emerald-200 dark:border-emerald-800/60">
            <div className="flex flex-wrap items-center justify-between gap-2 mb-2">
              <label className="text-xs font-bold uppercase tracking-wider text-emerald-800 dark:text-emerald-300 flex items-center gap-1.5">
                <Sparkles className="w-3.5 h-3.5 text-emerald-600" />
                <span>Simulate Negotiated Price Per Kg</span>
              </label>
              <div className="flex items-center gap-2">
                {loading && <Loader2 className="w-3.5 h-3.5 animate-spin text-emerald-600" />}
                <span className="text-xs text-stone-500 dark:text-stone-400">Agreed Price:</span>
                <span className="text-base font-black text-emerald-700 dark:text-emerald-300 bg-white dark:bg-stone-800 px-3 py-1 rounded-xl border border-emerald-300 dark:border-emerald-700 shadow-sm font-mono">
                  ₹{negotiatedPrice.toFixed(2)} / kg
                </span>
              </div>
            </div>

            <div className="space-y-1">
              <input
                type="range"
                min={Math.max(10, Math.floor(benchmarkMandi - 2))}
                max={Math.min(60, Math.ceil(retailCap))}
                step={0.5}
                value={negotiatedPrice}
                onChange={(e) => setNegotiatedPrice(Number(e.target.value))}
                className="w-full accent-emerald-600 cursor-pointer h-2 bg-emerald-200 dark:bg-emerald-900 rounded-lg"
              />
              <div className="flex justify-between text-[11px] text-stone-500 dark:text-stone-400 font-medium">
                <span>Mandi Floor: ₹{(benchmarkMandi - 2).toFixed(2)}/kg</span>
                <span className="text-emerald-700 dark:text-emerald-400 font-bold">
                  Quoted: ₹{initialQuoted.toFixed(2)}/kg
                </span>
                <span>City Wholesale Ceiling: ₹{retailCap.toFixed(2)}/kg</span>
              </div>
            </div>
          </div>

          {/* Side-by-Side Financial Comparison Matrix */}
          {audit && (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {/* Left Column: Mandi Auction Path */}
              <div className="p-5 rounded-2xl bg-stone-50 dark:bg-stone-800/60 border border-stone-200 dark:border-stone-700 flex flex-col justify-between">
                <div>
                  <div className="flex items-center justify-between pb-3 mb-3 border-b border-stone-200 dark:border-stone-700">
                    <span className="text-xs font-bold uppercase tracking-wider text-stone-500 dark:text-stone-400">
                      Option A: APMC Mandi Auction
                    </span>
                    <span className="text-xs font-bold text-amber-600 dark:text-amber-400">
                      Standard Channel
                    </span>
                  </div>

                  <div className="space-y-2.5 text-xs">
                    <div className="flex justify-between">
                      <span className="text-stone-600 dark:text-stone-400">
                        Gross Mandi Revenue ({quantityKg} kg × ₹{audit.mandiModalPricePerKg})
                      </span>
                      <span className="font-bold font-mono">
                        ₹{audit.mandiGrossRevenue.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </span>
                    </div>

                    <div className="flex justify-between text-red-600 dark:text-red-400">
                      <span className="flex items-center gap-1">
                        <Truck className="w-3 h-3" />
                        Full Transit Freight ({audit.distanceToMandiKm} km)
                      </span>
                      <span className="font-bold font-mono">
                        - ₹{audit.mandiTransportCost.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </span>
                    </div>

                    <div className="flex justify-between text-red-600 dark:text-red-400">
                      <span className="flex items-center gap-1">
                        <Percent className="w-3 h-3" />
                        APMC Cess & Commission (3.5%)
                      </span>
                      <span className="font-bold font-mono">
                        - ₹{audit.mandiApmcCessAndCommission.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </span>
                    </div>
                  </div>
                </div>

                <div className="mt-5 pt-3 border-t border-stone-200 dark:border-stone-700 flex items-center justify-between">
                  <span className="text-xs font-bold uppercase text-stone-700 dark:text-stone-300">
                    Mandi Net Earnings
                  </span>
                  <span className="text-lg font-black text-stone-900 dark:text-stone-100 font-mono">
                    ₹{audit.mandiNetEarnings.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                  </span>
                </div>
              </div>

              {/* Right Column: Direct En-Route Deal Path */}
              <div className="p-5 rounded-2xl bg-emerald-50/70 dark:bg-emerald-950/40 border border-emerald-300 dark:border-emerald-800 flex flex-col justify-between ring-2 ring-emerald-500/20 shadow-sm">
                <div>
                  <div className="flex items-center justify-between pb-3 mb-3 border-b border-emerald-200 dark:border-emerald-800">
                    <span className="text-xs font-bold uppercase tracking-wider text-emerald-800 dark:text-emerald-300">
                      Option B: Direct En-Route Deal
                    </span>
                    <span className="text-xs font-bold text-emerald-700 dark:text-emerald-400 bg-emerald-100 dark:bg-emerald-900 px-2 py-0.5 rounded-full">
                      Recommended Direct
                    </span>
                  </div>

                  <div className="space-y-2.5 text-xs">
                    <div className="flex justify-between">
                      <span className="text-stone-700 dark:text-stone-300">
                        Gross Revenue ({quantityKg} kg × ₹{audit.directAgreedPricePerKg})
                      </span>
                      <span className="font-bold text-emerald-800 dark:text-emerald-300 font-mono">
                        ₹{audit.directGrossRevenue.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </span>
                    </div>

                    <div className="flex justify-between text-stone-600 dark:text-stone-400">
                      <span className="flex items-center gap-1">
                        <Truck className="w-3 h-3 text-emerald-600" />
                        Shorter Transit ({audit.distanceToBuyerKm} km)
                      </span>
                      <span className="font-bold font-mono">
                        - ₹{audit.directTransportCost.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </span>
                    </div>

                    <div className="flex justify-between text-emerald-700 dark:text-emerald-400 font-semibold">
                      <span className="flex items-center gap-1">
                        <CheckCircle2 className="w-3 h-3" />
                        APMC Cess / Agent Commission
                      </span>
                      <span className="font-bold font-mono">₹0.00 (Exempt)</span>
                    </div>
                  </div>
                </div>

                <div className="mt-5 pt-3 border-t border-emerald-200 dark:border-emerald-800 flex items-center justify-between">
                  <span className="text-xs font-bold uppercase text-emerald-900 dark:text-emerald-200">
                    Direct Net Earnings
                  </span>
                  <span className="text-xl font-black text-emerald-700 dark:text-emerald-300 font-mono">
                    ₹{audit.directNetEarnings.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                  </span>
                </div>
              </div>
            </div>
          )}

          {/* Advantage Callout Bar */}
          {audit && (
            <div className="p-4 rounded-2xl bg-gradient-to-r from-emerald-600 to-teal-700 text-white shadow-md">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div className="flex items-center gap-3">
                  <div className="p-2 rounded-xl bg-white/20 text-white">
                    <TrendingUp className="w-6 h-6" />
                  </div>
                  <div>
                    <span className="text-xs uppercase tracking-wider text-emerald-100 font-bold block">
                      Net Farmer Economic Advantage
                    </span>
                    <div className="text-2xl font-black font-mono">
                      +₹{audit.netFarmerAdvantage.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      <span className="text-sm font-semibold text-emerald-100 ml-2">
                        (+
                        {audit.mandiNetEarnings > 0
                          ? ((audit.netFarmerAdvantage / audit.mandiNetEarnings) * 100).toFixed(1)
                          : 0}
                        % extra profit)
                      </span>
                    </div>
                  </div>
                </div>

                {/* Savings Pill breakdown */}
                <div className="flex items-center gap-2 text-xs">
                  <span className="bg-white/15 px-3 py-1.5 rounded-xl">
                    Fuel Saved: ₹{audit.transportCostSavings.toFixed(2)} ({audit.fuelSavingsDistanceKm} km)
                  </span>
                  <span className="bg-white/15 px-3 py-1.5 rounded-xl">
                    Cess Saved: ₹{audit.commissionSavings.toFixed(2)}
                  </span>
                </div>
              </div>

              <div className="mt-3 pt-2.5 border-t border-white/20 text-xs text-emerald-100">
                {audit.auditSummary}
              </div>
            </div>
          )}
        </div>

        {/* Modal Action Footer */}
        <div className="flex flex-wrap items-center justify-between gap-3 px-6 py-4 border-t border-stone-200 dark:border-stone-800 bg-stone-50 dark:bg-stone-950">
          <div className="text-xs text-stone-500 dark:text-stone-400">
            Decision 3: Lock-in pre-agreed terms with buyer before dispatching truck.
          </div>

          <div className="flex items-center gap-2">
            <button
              onClick={onClose}
              className="px-4 py-2 text-stone-600 dark:text-stone-400 hover:text-stone-900 font-semibold text-xs rounded-xl"
            >
              Cancel
            </button>

            <button
              onClick={handleWhatsAppConfirm}
              className="flex items-center gap-1.5 bg-emerald-600 hover:bg-emerald-700 active:bg-emerald-800 text-white font-bold py-2.5 px-4 rounded-xl shadow-sm text-xs transition-colors"
            >
              <MessageCircle className="w-4 h-4" />
              <span>Confirm Deal on WhatsApp</span>
            </button>
          </div>
        </div>
      </div>
    </div>,
    document.body
  );
};
