import React from 'react';
import {
  Search,
  ArrowLeftRight,
  ShieldCheck,
  MapPin,
  Truck,
  RotateCcw,
} from 'lucide-react';
import { CommodityIcon } from '../ui/CommodityIcon';
import { cn } from '../../utils/cn';

interface BuyerFiltersToolbarProps {
  districts: string[];
  commodities: string[];
  buyerTypes: string[];
  highwayCorridors: string[];

  originDistrict: string;
  destinationDistrict: string;
  selectedCommodity: string;
  selectedBuyerType: string;
  selectedCorridor: string;
  verifiedOnly: boolean;
  searchQuery: string;
  quantityKg: number;

  onChangeOrigin: (val: string) => void;
  onChangeDestination: (val: string) => void;
  onSwapDistricts: () => void;
  onChangeCommodity: (val: string) => void;
  onChangeBuyerType: (val: string) => void;
  onChangeCorridor: (val: string) => void;
  onToggleVerified: () => void;
  onChangeSearch: (val: string) => void;
  onChangeQuantity: (val: number) => void;
  onResetFilters: () => void;
}

export const BuyerFiltersToolbar: React.FC<BuyerFiltersToolbarProps> = ({
  districts,
  commodities,
  buyerTypes,
  highwayCorridors,
  originDistrict,
  destinationDistrict,
  selectedCommodity,
  selectedBuyerType,
  selectedCorridor,
  verifiedOnly,
  searchQuery,
  quantityKg,
  onChangeOrigin,
  onChangeDestination,
  onSwapDistricts,
  onChangeCommodity,
  onChangeBuyerType,
  onChangeCorridor,
  onToggleVerified,
  onChangeSearch,
  onChangeQuantity,
  onResetFilters,
}) => {
  const originOptions = originDistrict && !districts.includes(originDistrict)
    ? [originDistrict, ...districts]
    : districts;
  const destinationOptions = destinationDistrict && !districts.includes(destinationDistrict)
    ? [destinationDistrict, ...districts]
    : districts;

  return (
    <div className="bg-white border border-emerald-900/10 rounded-2xl p-5 shadow-sm space-y-4">
      {/* Row 1: Corridor Route Origin & Destination */}
      <div className="grid grid-cols-1 md:grid-cols-12 gap-3 items-center">
        {/* Origin District */}
        <div className="md:col-span-5">
          <label className="block text-xs font-bold uppercase tracking-wider text-surface-muted mb-1">
            Origin Farm District
          </label>
          <div className="relative">
            <MapPin className="w-4 h-4 text-forest absolute left-3 top-1/2 -translate-y-1/2" />
            <select
              value={originDistrict}
              onChange={(e) => onChangeOrigin(e.target.value)}
              className="w-full pl-9 pr-4 py-2.5 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-sm font-semibold text-surface-darkCharcoal focus:ring-2 focus:ring-forest outline-none cursor-pointer"
            >
              {originOptions.map((d) => (
                <option key={d} value={d}>
                  {d}
                </option>
              ))}
            </select>
          </div>
        </div>

        {/* Swap Button */}
        <div className="md:col-span-2 flex justify-center pt-2 md:pt-4">
          <button
            onClick={onSwapDistricts}
            title="Swap Origin & Destination"
            className="p-2.5 rounded-xl border border-emerald-900/10 hover:bg-forest-lightSage/50 hover:border-forest/40 text-surface-charcoal transition-colors shadow-xs cursor-pointer"
          >
            <ArrowLeftRight className="w-4 h-4 text-forest" />
          </button>
        </div>

        {/* Destination District */}
        <div className="md:col-span-5">
          <label className="block text-xs font-bold uppercase tracking-wider text-surface-muted mb-1">
            Destination APMC Mandi
          </label>
          <div className="relative">
            <Truck className="w-4 h-4 text-forest absolute left-3 top-1/2 -translate-y-1/2" />
            <select
              value={destinationDistrict}
              onChange={(e) => onChangeDestination(e.target.value)}
              className="w-full pl-9 pr-4 py-2.5 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-sm font-semibold text-surface-darkCharcoal focus:ring-2 focus:ring-forest outline-none cursor-pointer"
            >
              {destinationOptions.map((d) => (
                <option key={d} value={d}>
                  {d}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Row 2: Commodity Filter Chips */}
      <div>
        <label className="block text-xs font-bold uppercase tracking-wider text-surface-muted mb-2">
          Target Crop / Commodity
        </label>
        <div className="flex flex-wrap items-center gap-2">
          {commodities.map((comm) => {
            const isSelected = selectedCommodity.toLowerCase() === comm.toLowerCase();
            return (
              <button
                key={comm}
                onClick={() => onChangeCommodity(comm)}
                className={cn(
                  'flex items-center gap-2 px-3.5 py-1.5 rounded-full text-xs font-bold transition-all border cursor-pointer',
                  isSelected
                    ? 'bg-forest text-white border-forest shadow-xs'
                    : 'bg-[#F8FAF7] text-surface-charcoal border-emerald-900/10 hover:border-forest/40'
                )}
              >
                <CommodityIcon commodity={comm} size={15} />
                <span>{comm}</span>
              </button>
            );
          })}
        </div>
      </div>

      {/* Row 3: Secondary Filters */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-3 pt-2 border-t border-emerald-900/10">
        {/* Quantity (kg) */}
        <div>
          <label className="block text-[11px] font-semibold text-surface-muted uppercase tracking-wider mb-1">
            Truckload Lot (Kg)
          </label>
          <input
            type="number"
            min={100}
            step={100}
            value={quantityKg}
            onChange={(e) => onChangeQuantity(Math.max(100, Number(e.target.value)))}
            className="w-full px-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-1 focus:ring-forest"
          />
        </div>

        {/* Buyer Type */}
        <div>
          <label className="block text-[11px] font-semibold text-surface-muted uppercase tracking-wider mb-1">
            Buyer Type
          </label>
          <select
            value={selectedBuyerType}
            onChange={(e) => onChangeBuyerType(e.target.value)}
            className="w-full px-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-1 focus:ring-forest cursor-pointer"
          >
            <option value="">All Buyer Types</option>
            {buyerTypes.map((t) => (
              <option key={t} value={t}>
                {t.replace(/_/g, ' ')}
              </option>
            ))}
          </select>
        </div>

        {/* Highway Corridor */}
        <div>
          <label className="block text-[11px] font-semibold text-surface-muted uppercase tracking-wider mb-1">
            Highway Corridor
          </label>
          <select
            value={selectedCorridor}
            onChange={(e) => onChangeCorridor(e.target.value)}
            className="w-full px-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-1 focus:ring-forest cursor-pointer"
          >
            <option value="">Auto Corridor (from route)</option>
            {highwayCorridors.map((c) => (
              <option key={c} value={c}>
                {c} Corridor
              </option>
            ))}
          </select>
        </div>

        {/* Search */}
        <div>
          <label className="block text-[11px] font-semibold text-surface-muted uppercase tracking-wider mb-1">
            Search Landmark / Name
          </label>
          <div className="relative">
            <Search className="w-3.5 h-3.5 text-surface-muted absolute left-2.5 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              placeholder="e.g. Hoskote, Dhaba..."
              value={searchQuery}
              onChange={(e) => onChangeSearch(e.target.value)}
              className="w-full pl-8 pr-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-1 focus:ring-forest"
            />
          </div>
        </div>

        {/* Verified Toggle & Reset */}
        <div className="flex items-end gap-2">
          <button
            onClick={onToggleVerified}
            className={cn(
              'flex-1 flex items-center justify-center gap-1.5 py-2 px-2.5 rounded-xl border text-xs font-bold transition-all cursor-pointer',
              verifiedOnly
                ? 'bg-forest-lightSage border-forest text-forest shadow-xs'
                : 'bg-[#F8FAF7] border-emerald-900/10 text-surface-charcoal hover:border-forest/40'
            )}
          >
            <ShieldCheck className="w-3.5 h-3.5 text-forest" />
            <span>Verified</span>
          </button>

          <button
            onClick={onResetFilters}
            title="Reset Filters"
            className="p-2 rounded-xl border border-emerald-900/10 hover:bg-[#F8FAF7] text-surface-muted transition-colors cursor-pointer"
          >
            <RotateCcw className="w-4 h-4" />
          </button>
        </div>
      </div>
    </div>
  );
};
