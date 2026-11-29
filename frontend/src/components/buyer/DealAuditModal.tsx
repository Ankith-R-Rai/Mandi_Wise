import React, { useState, useEffect } from 'react';
import { createPortal } from 'react-dom';
import {
  X,
  Calculator,
  ShieldCheck,
  TrendingUp,
  MessageCircle,
  Truck,
  Percent,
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
  const buyerCapacity = matchedComm?.buyingCapacityKg || 250;
  const maxPartialAllocation = Math.min(quantityKg, Math.max(buyerCapacity, 300));

  // States
  const [buyerVolume, setBuyerVolume] = useState<number>(
    Math.min(quantityKg, buyerCapacity > 0 ? buyerCapacity : 200)
  );
  const [negotiatedPrice, setNegotiatedPrice] = useState<number>(initialQuoted);
  const [audit, setAudit] = useState<DealAuditResponse | null>(null);
  const [loading, setLoading] = useState<boolean>(true);

  // Recalculate audit whenever parameters change
  useEffect(() => {
    let isCancelled = false;
    setLoading(true);

    buyerService
      .calculateDealAudit({
        buyerId: buyer.id,
        commodityName,
        quantityKg,
        buyerVolumeKg: buyerVolume,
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
  }, [buyer.id, commodityName, quantityKg, buyerVolume, originDistrict, destinationDistrict, negotiatedPrice]);

  const handleWhatsAppConfirm = () => {
    if (!audit) return;
    const rawPhone = buyer.phoneNumber.replace(/[^0-9]/g, '');
    const phone = rawPhone.startsWith('91') ? rawPhone : `91${rawPhone}`;
    const text = encodeURIComponent(
      `Hello ${buyer.name}, I reviewed your MandiWise listing for ${commodityName}. I propose an en-route drop-off of ${Math.round(buyerVolume)} kg at ₹${negotiatedPrice.toFixed(2)}/kg (Total: ₹${(buyerVolume * negotiatedPrice).toLocaleString('en-IN')}). Please confirm acceptance.`
    );
    window.open(`https://wa.me/${phone}?text=${text}`, '_blank');
  };

  const mandiRemainingVolume = Math.max(0, quantityKg - buyerVolume);

  return createPortal(
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 backdrop-blur-sm animate-fade-in">
      <div className="relative w-full max-w-3xl bg-white border border-emerald-900/15 rounded-3xl shadow-2xl overflow-hidden flex flex-col max-h-[92vh] text-surface-charcoal">
        {/* Clean Modal Header */}
        <div className="flex items-center justify-between px-6 py-5 border-b border-emerald-900/10 bg-[#F5F9F6]">
          <div className="flex items-center gap-3">
            <div className="p-2.5 rounded-2xl bg-forest-lightSage text-forest border border-forest-sage">
              <Calculator className="w-5 h-5" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <span className="text-xs font-bold uppercase tracking-wider text-forest bg-white px-2.5 py-0.5 rounded-full border border-emerald-900/10">
                  Split-Lot Route Profit Audit
                </span>
                {buyer.verificationStatus === 'VERIFIED' && (
                  <span className="inline-flex items-center gap-1 text-[11px] font-bold text-emerald-700 bg-emerald-100 px-2.5 py-0.5 rounded-full">
                    <ShieldCheck className="w-3.5 h-3.5" />
                    Verified
                  </span>
                )}
              </div>
              <h3 className="text-base font-bold text-surface-darkCharcoal mt-0.5">
                {buyer.name} — Partial En-Route Sale + Mandi Remainder
              </h3>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-2 text-surface-muted hover:text-surface-darkCharcoal hover:bg-forest-lightSage/50 rounded-xl transition-colors cursor-pointer"
            aria-label="Close"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Modal Body */}
        <div className="p-6 overflow-y-auto space-y-5">
          {/* Produce Summary Strip */}
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 p-4 rounded-2xl bg-[#F8FAF7] border border-emerald-900/10">
            <div>
              <span className="text-[11px] font-bold text-surface-muted uppercase tracking-wider block">
                Total Truckload
              </span>
              <div className="flex items-center gap-1.5 mt-0.5 font-bold text-surface-darkCharcoal text-sm">
                <CommodityIcon commodity={commodityName} size={16} />
                <span>{quantityKg.toLocaleString()} kg {commodityName}</span>
              </div>
            </div>
            <div>
              <span className="text-[11px] font-bold text-surface-muted uppercase tracking-wider block">
                Transit Highway
              </span>
              <span className="text-sm font-bold text-surface-darkCharcoal block mt-0.5">
                {originDistrict} → {destinationDistrict}
              </span>
            </div>
            <div>
              <span className="text-[11px] font-bold text-surface-muted uppercase tracking-wider block">
                Mandi Benchmark Rate
              </span>
              <span className="text-sm font-bold text-amber-700 font-mono block mt-0.5">
                ₹{benchmarkMandi.toFixed(2)} / kg
              </span>
            </div>
            <div>
              <span className="text-[11px] font-bold text-surface-muted uppercase tracking-wider block">
                Buyer Offered Rate
              </span>
              <span className="text-sm font-bold text-forest font-mono block mt-0.5">
                ₹{negotiatedPrice.toFixed(2)} / kg
              </span>
            </div>
          </div>

          {/* Realistic Split-Lot Volume Controller */}
          <div className="p-4 rounded-2xl bg-forest-lightSage/40 border border-forest-sage">
            <div className="flex flex-wrap items-center justify-between gap-2 mb-2">
              <label className="text-xs font-bold uppercase tracking-wider text-forest flex items-center gap-1.5">
                <span>Produce Lot Split Allocation</span>
                {loading && <Loader2 className="w-3.5 h-3.5 animate-spin text-forest" />}
              </label>
              <div className="flex items-center gap-2 text-xs">
                <span className="text-surface-muted">Allocated to Buyer:</span>
                <span className="font-mono font-bold text-forest bg-white px-2.5 py-1 rounded-lg border border-forest-sage shadow-xs">
                  {Math.round(buyerVolume)} kg
                </span>
                <span className="text-surface-muted">| To Mandi:</span>
                <span className="font-mono font-bold text-surface-darkCharcoal bg-white px-2.5 py-1 rounded-lg border border-emerald-900/10 shadow-xs">
                  {Math.round(mandiRemainingVolume)} kg
                </span>
              </div>
            </div>

            <div className="space-y-1.5">
              <input
                type="range"
                min={50}
                max={maxPartialAllocation}
                step={25}
                value={buyerVolume}
                onChange={(e) => setBuyerVolume(Number(e.target.value))}
                className="w-full accent-forest cursor-pointer h-2 bg-emerald-200 rounded-lg"
              />
              <div className="flex justify-between text-[11px] text-surface-muted font-medium">
                <span>Min: 50 kg</span>
                <span className="text-forest font-semibold">
                  Buyer Daily Capacity: ~{buyerCapacity} kg
                </span>
                <span>Max: {maxPartialAllocation} kg</span>
              </div>
            </div>
          </div>

          {/* Negotiated Price Adjustment Slider */}
          <div className="p-4 rounded-2xl bg-[#F8FAF7] border border-emerald-900/10">
            <div className="flex flex-wrap items-center justify-between gap-2 mb-2">
              <label className="text-xs font-bold uppercase tracking-wider text-surface-darkCharcoal">
                Negotiate Agreed Rate with Buyer
              </label>
              <div className="font-mono font-bold text-forest bg-white px-3 py-1 rounded-xl border border-emerald-900/15 shadow-xs text-sm">
                ₹{negotiatedPrice.toFixed(2)} / kg
              </div>
            </div>

            <div className="space-y-1">
              <input
                type="range"
                min={Math.max(12, Math.floor(benchmarkMandi))}
                max={Math.min(60, Math.ceil(benchmarkMandi + 12))}
                step={0.5}
                value={negotiatedPrice}
                onChange={(e) => setNegotiatedPrice(Number(e.target.value))}
                className="w-full accent-forest cursor-pointer h-2 bg-stone-200 rounded-lg"
              />
              <div className="flex justify-between text-[11px] text-surface-muted font-medium">
                <span>Floor: Mandi Rate (₹{benchmarkMandi.toFixed(2)})</span>
                <span className="text-forest font-bold">
                  Premium: +₹{(negotiatedPrice - benchmarkMandi).toFixed(2)}/kg
                </span>
                <span>City Retail: ₹{(benchmarkMandi + 12).toFixed(2)}</span>
              </div>
            </div>
          </div>

          {/* Side-by-Side Comparison Receipts */}
          {audit && (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {/* Option A: 100% Sold at APMC Mandi */}
              <div className="p-5 rounded-2xl bg-[#F9FAF8] border border-emerald-900/10 flex flex-col justify-between">
                <div>
                  <div className="flex items-center justify-between pb-3 mb-3 border-b border-emerald-900/10">
                    <span className="text-xs font-bold uppercase tracking-wider text-surface-muted">
                      Option A: Standard Mandi Sale
                    </span>
                    <span className="text-[11px] font-bold text-surface-muted bg-white px-2.5 py-0.5 rounded-full border border-emerald-900/10">
                      100% Volume to Mandi
                    </span>
                  </div>

                  <div className="space-y-2.5 text-xs">
                    <div className="flex justify-between">
                      <span className="text-surface-muted">
                        Gross Mandi Auction ({quantityKg} kg × ₹{audit.mandiModalPricePerKg})
                      </span>
                      <span className="font-bold font-mono text-surface-darkCharcoal">
                        ₹{audit.mandiGrossRevenue.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </span>
                    </div>

                    <div className="flex justify-between text-rose-700">
                      <span className="flex items-center gap-1">
                        <Truck className="w-3.5 h-3.5" />
                        Full Transit Freight ({audit.distanceToMandiKm} km)
                      </span>
                      <span className="font-bold font-mono">
                        - ₹{audit.mandiTransportCost.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </span>
                    </div>

                    <div className="flex justify-between text-rose-700">
                      <span className="flex items-center gap-1">
                        <Percent className="w-3.5 h-3.5" />
                        APMC Market Cess &amp; Fee (3.5%)
                      </span>
                      <span className="font-bold font-mono">
                        - ₹{audit.mandiApmcCessAndCommission.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </span>
                    </div>
                  </div>
                </div>

                <div className="mt-5 pt-3 border-t border-emerald-900/10 flex items-center justify-between">
                  <span className="text-xs font-bold uppercase text-surface-darkCharcoal">
                    Net Take-Home
                  </span>
                  <span className="text-lg font-black text-surface-darkCharcoal font-mono">
                    ₹{audit.mandiNetEarnings.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                  </span>
                </div>
              </div>

              {/* Option B: Hybrid En-Route Strategy */}
              <div className="p-5 rounded-2xl bg-white border-2 border-forest/30 flex flex-col justify-between shadow-xs">
                <div>
                  <div className="flex items-center justify-between pb-3 mb-3 border-b border-emerald-900/10">
                    <span className="text-xs font-bold uppercase tracking-wider text-forest">
                      Option B: Hybrid Route Deal
                    </span>
                    <span className="text-[11px] font-bold text-forest bg-forest-lightSage px-2.5 py-0.5 rounded-full border border-forest-sage">
                      Recommended Strategy
                    </span>
                  </div>

                  <div className="space-y-2.5 text-xs">
                    <div className="flex justify-between">
                      <span className="text-forest font-semibold">
                        Direct Buyer ({Math.round(audit.buyerVolumeKg)} kg × ₹{audit.directAgreedPricePerKg})
                      </span>
                      <span className="font-bold font-mono text-forest">
                        ₹{audit.buyerPortionGrossRevenue.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </span>
                    </div>

                    <div className="flex justify-between">
                      <span className="text-surface-muted">
                        Mandi Remainder ({Math.round(audit.mandiVolumeKg)} kg × ₹{audit.mandiModalPricePerKg})
                      </span>
                      <span className="font-bold font-mono text-surface-darkCharcoal">
                        ₹{audit.mandiPortionGrossRevenue.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </span>
                    </div>

                    <div className="flex justify-between font-bold text-surface-darkCharcoal pt-1 border-t border-dashed border-emerald-900/10">
                      <span>Combined Gross Revenue</span>
                      <span className="font-mono text-forest">
                        ₹{audit.hybridTotalGrossRevenue.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </span>
                    </div>

                    <div className="flex justify-between text-surface-muted">
                      <span className="flex items-center gap-1">
                        <Truck className="w-3.5 h-3.5" />
                        Freight (covers full trip)
                      </span>
                      <span className="font-bold font-mono">
                        - ₹{audit.hybridTransportCost.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </span>
                    </div>

                    <div className="flex justify-between text-surface-muted">
                      <span className="flex items-center gap-1">
                        <Percent className="w-3.5 h-3.5 text-forest" />
                        APMC Cess (on {Math.round(audit.mandiVolumeKg)} kg only)
                      </span>
                      <span className="font-bold font-mono">
                        - ₹{audit.hybridMandiCess.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      </span>
                    </div>

                    <div className="flex justify-between text-emerald-800 font-semibold bg-emerald-50 px-2 py-1 rounded-md">
                      <span className="flex items-center gap-1">
                        <CheckCircle2 className="w-3 h-3 text-forest" />
                        Direct Sale APMC Cess Exemption
                      </span>
                      <span className="font-bold font-mono">
                        +₹{audit.commissionSavings.toLocaleString('en-IN', { minimumFractionDigits: 2 })} saved
                      </span>
                    </div>
                  </div>
                </div>

                <div className="mt-5 pt-3 border-t border-emerald-900/10 flex items-center justify-between">
                  <span className="text-xs font-bold uppercase text-forest">
                    Combined Net Take-Home
                  </span>
                  <span className="text-xl font-black text-forest font-mono">
                    ₹{audit.hybridNetEarnings.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                  </span>
                </div>
              </div>
            </div>
          )}

          {/* Executive Net Advantage Banner */}
          {audit && (
            <div className="p-4 rounded-2xl bg-gradient-to-r from-forest to-forest-deep text-white shadow-md">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div className="flex items-center gap-3">
                  <div className="p-2.5 rounded-xl bg-white/15 text-white">
                    <TrendingUp className="w-6 h-6" />
                  </div>
                  <div>
                    <span className="text-xs uppercase tracking-wider text-emerald-200 font-bold block">
                      Net Farmer Economic Advantage
                    </span>
                    <div className="text-2xl font-black font-mono">
                      +₹{audit.netFarmerAdvantage.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                      <span className="text-xs font-semibold text-emerald-200 ml-2">
                        (+
                        {audit.mandiNetEarnings > 0
                          ? ((audit.netFarmerAdvantage / audit.mandiNetEarnings) * 100).toFixed(1)
                          : 0}
                        % extra profit)
                      </span>
                    </div>
                  </div>
                </div>

                <div className="flex items-center gap-2 text-xs">
                  <span className="bg-white/15 px-3 py-1.5 rounded-xl">
                    Rate Boost: +₹{audit.grossRevenueBoost.toFixed(2)}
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
        <div className="flex flex-wrap items-center justify-between gap-3 px-6 py-4 border-t border-emerald-900/10 bg-[#F5F9F6]">
          <div className="text-xs text-surface-muted">
            Lock in partial lot with buyer before dispatching truck.
          </div>

          <div className="flex items-center gap-2">
            <button
              onClick={onClose}
              className="px-4 py-2 text-surface-muted hover:text-surface-darkCharcoal font-semibold text-xs rounded-xl cursor-pointer"
            >
              Close
            </button>

            <button
              onClick={handleWhatsAppConfirm}
              className="flex items-center gap-1.5 bg-forest hover:bg-forest-deep text-white font-bold py-2.5 px-4 rounded-xl shadow-sm text-xs transition-colors cursor-pointer"
            >
              <MessageCircle className="w-4 h-4 text-emerald-200" />
              <span>Lock-In {Math.round(buyerVolume)} kg on WhatsApp</span>
            </button>
          </div>
        </div>
      </div>
    </div>,
    document.body
  );
};
