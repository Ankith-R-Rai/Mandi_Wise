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
  return (
    <div className="bg-white dark:bg-stone-900 border border-stone-200 dark:border-stone-800 rounded-2xl p-5 shadow-sm space-y-4">
      {/* Row 1: Corridor Route Origin & Destination */}
      <div className="grid grid-cols-1 md:grid-cols-12 gap-3 items-center">
        {/* Origin District */}
        <div className="md:col-span-5">
          <label className="block text-xs font-bold uppercase tracking-wider text-stone-500 dark:text-stone-400 mb-1">
            Origin Farm District
          </label>
          <div className="relative">
            <MapPin className="w-4 h-4 text-emerald-600 dark:text-emerald-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <select
              value={originDistrict}
              onChange={(e) => onChangeOrigin(e.target.value)}
              className="w-full pl-9 pr-4 py-2.5 bg-stone-50 dark:bg-stone-800 border border-stone-200 dark:border-stone-700 rounded-xl text-sm font-semibold text-stone-900 dark:text-stone-100 focus:ring-2 focus:ring-emerald-500 outline-none"
            >
              {districts.map((d) => (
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
            className="p-2.5 rounded-xl border border-stone-200 dark:border-stone-700 hover:bg-emerald-50 dark:hover:bg-emerald-950/50 hover:border-emerald-300 text-stone-600 dark:text-stone-300 transition-colors shadow-sm"
          >
            <ArrowLeftRight className="w-4 h-4 text-emerald-600 dark:text-emerald-400" />
          </button>
        </div>

        {/* Destination District */}
        <div className="md:col-span-5">
          <label className="block text-xs font-bold uppercase tracking-wider text-stone-500 dark:text-stone-400 mb-1">
            Destination Mandi / City
          </label>
          <div className="relative">
            <Truck className="w-4 h-4 text-indigo-600 dark:text-indigo-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <select
              value={destinationDistrict}
              onChange={(e) => onChangeDestination(e.target.value)}
              className="w-full pl-9 pr-4 py-2.5 bg-stone-50 dark:bg-stone-800 border border-stone-200 dark:border-stone-700 rounded-xl text-sm font-semibold text-stone-900 dark:text-stone-100 focus:ring-2 focus:ring-indigo-500 outline-none"
            >
              {districts.map((d) => (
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
        <label className="block text-xs font-bold uppercase tracking-wider text-stone-500 dark:text-stone-400 mb-2">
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
                  'flex items-center gap-2 px-3.5 py-1.5 rounded-full text-xs font-bold transition-all border',
                  isSelected
                    ? 'bg-emerald-600 text-white border-emerald-600 shadow-sm'
                    : 'bg-stone-50 dark:bg-stone-800 text-stone-700 dark:text-stone-300 border-stone-200 dark:border-stone-700 hover:border-emerald-400'
                )}
              >
                <CommodityIcon commodity={comm} size={15} />
                <span>{comm}</span>
              </button>
            );
          })}
        </div>
      </div>

      {/* Row 3: Secondary Filters (Buyer Type, Corridor, Verified Only, Search, Quantity) */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-3 pt-2 border-t border-stone-100 dark:border-stone-800">
        {/* Quantity (kg) */}
        <div>
          <label className="block text-[11px] font-semibold text-stone-500 dark:text-stone-400 uppercase tracking-wider mb-1">
            Produce Lot (Kg)
          </label>
          <input
            type="number"
            min={100}
            step={100}
            value={quantityKg}
            onChange={(e) => onChangeQuantity(Math.max(100, Number(e.target.value)))}
            className="w-full px-3 py-2 bg-stone-50 dark:bg-stone-800 border border-stone-200 dark:border-stone-700 rounded-xl text-xs font-semibold text-stone-900 dark:text-stone-100 outline-none focus:ring-1 focus:ring-emerald-500"
          />
        </div>

        {/* Buyer Type */}
        <div>
          <label className="block text-[11px] font-semibold text-stone-500 dark:text-stone-400 uppercase tracking-wider mb-1">
            Buyer Type
          </label>
          <select
            value={selectedBuyerType}
            onChange={(e) => onChangeBuyerType(e.target.value)}
            className="w-full px-3 py-2 bg-stone-50 dark:bg-stone-800 border border-stone-200 dark:border-stone-700 rounded-xl text-xs font-semibold text-stone-900 dark:text-stone-100 outline-none focus:ring-1 focus:ring-emerald-500"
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
          <label className="block text-[11px] font-semibold text-stone-500 dark:text-stone-400 uppercase tracking-wider mb-1">
            Highway Corridor
          </label>
          <select
            value={selectedCorridor}
            onChange={(e) => onChangeCorridor(e.target.value)}
            className="w-full px-3 py-2 bg-stone-50 dark:bg-stone-800 border border-stone-200 dark:border-stone-700 rounded-xl text-xs font-semibold text-stone-900 dark:text-stone-100 outline-none focus:ring-1 focus:ring-emerald-500"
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
          <label className="block text-[11px] font-semibold text-stone-500 dark:text-stone-400 uppercase tracking-wider mb-1">
            Search Landmark / Name
          </label>
          <div className="relative">
            <Search className="w-3.5 h-3.5 text-stone-400 absolute left-2.5 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              placeholder="e.g. Hoskote, Dhaba..."
              value={searchQuery}
              onChange={(e) => onChangeSearch(e.target.value)}
              className="w-full pl-8 pr-3 py-2 bg-stone-50 dark:bg-stone-800 border border-stone-200 dark:border-stone-700 rounded-xl text-xs font-semibold text-stone-900 dark:text-stone-100 outline-none focus:ring-1 focus:ring-emerald-500"
            />
          </div>
        </div>

        {/* Verified Toggle & Reset */}
        <div className="flex items-end gap-2">
          <button
            onClick={onToggleVerified}
            className={cn(
              'flex-1 flex items-center justify-center gap-1.5 py-2 px-2.5 rounded-xl border text-xs font-bold transition-all',
              verifiedOnly
                ? 'bg-emerald-100 dark:bg-emerald-950/60 border-emerald-500 text-emerald-800 dark:text-emerald-300 shadow-sm'
                : 'bg-stone-50 dark:bg-stone-800 border-stone-200 dark:border-stone-700 text-stone-600 dark:text-stone-400 hover:border-emerald-300'
            )}
          >
            <ShieldCheck className="w-3.5 h-3.5 text-emerald-600 dark:text-emerald-400" />
            <span>Verified</span>
          </button>

          <button
            onClick={onResetFilters}
            title="Reset Filters"
            className="p-2 rounded-xl border border-stone-200 dark:border-stone-700 hover:bg-stone-100 dark:hover:bg-stone-800 text-stone-500 transition-colors"
          >
            <RotateCcw className="w-4 h-4" />
          </button>
        </div>
      </div>
    </div>
  );
};
