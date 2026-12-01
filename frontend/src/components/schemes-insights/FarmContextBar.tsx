import React from 'react';
import {
  MapPin,
  RefreshCw,
  RotateCcw,
  UserCheck,
  UserX,
  AlertCircle,
  Droplets,
  Layers,
  Calendar,
  Maximize2,
  Users,
} from 'lucide-react';
import type { FarmContextState, FarmerContextSnapshot, SchemeFilterOptions } from '../../types/schemesInsights';
import { CommodityIcon } from '../ui/CommodityIcon';
import { cn } from '../../utils/cn';

interface FarmContextBarProps {
  context: FarmContextState;
  filterOptions: SchemeFilterOptions;
  profileSnapshot: FarmerContextSnapshot | null;
  isAuthenticated: boolean;
  onChangeContext: (next: FarmContextState) => void;
  onSyncProfile: () => void;
  onResetContext: () => void;
}

const FARMER_CATEGORY_LABELS: Record<string, string> = {
  SMALL_MARGINAL: 'Small / Marginal (<= 5 ac)',
  MEDIUM_LARGE: 'Medium / Large (> 5 ac)',
  TENANT: 'Tenant / Sharecropper',
  FPO_MEMBER: 'FPO / SHG Member',
};

const IRRIGATION_LABELS: Record<string, string> = {
  RAINFED: 'Rainfed (Dryland)',
  DRIP: 'Drip / Sprinkler',
  BOREWELL: 'Borewell / Open Well',
  CANAL: 'Canal / Surface',
};

const SOIL_LABELS: Record<string, string> = {
  RED_LOAM: 'Red Loam / Sandy Loam',
  BLACK_COTTON: 'Black Cotton (Vertisol)',
  LATERITE: 'Laterite Soil',
  ALLUVIAL: 'Alluvial / Loamy',
};

const SEASON_LABELS: Record<string, string> = {
  KHARIF: 'Kharif (Monsoon)',
  RABI: 'Rabi (Winter)',
  ZAID: 'Summer / Zaid',
};

export const FarmContextBar: React.FC<FarmContextBarProps> = ({
  context,
  filterOptions,
  profileSnapshot,
  isAuthenticated,
  onChangeContext,
  onSyncProfile,
  onResetContext,
}) => {
  const updateField = <K extends keyof FarmContextState>(key: K, value: FarmContextState[K]) => {
    onChangeContext({ ...context, [key]: value });
  };

  const missingCount = [
    !context.district,
    !context.landAreaAcres,
    !context.farmerCategory,
    !context.irrigationType,
    !context.soilType,
    !context.season,
  ].filter(Boolean).length;

  return (
    <div className="bg-white border border-emerald-900/10 rounded-3xl p-5 sm:p-6 shadow-sm space-y-4">
      {/* Header Row */}
      <div className="flex flex-wrap items-center justify-between gap-3 pb-3 border-b border-emerald-900/10">
        <div className="flex flex-wrap items-center gap-2.5">
          {isAuthenticated && profileSnapshot?.hasFarmProfile ? (
            <span className="inline-flex items-center gap-1.5 text-xs font-bold px-3 py-1 rounded-full bg-forest-lightSage text-forest border border-forest-sage">
              <UserCheck className="w-3.5 h-3.5 text-forest" />
              Profile Synced ({profileSnapshot.district || 'Karnataka'})
            </span>
          ) : (
            <span className="inline-flex items-center gap-1.5 text-xs font-semibold px-3 py-1 rounded-full bg-[#F8FAF7] text-surface-charcoal border border-emerald-900/10">
              <UserX className="w-3.5 h-3.5 text-surface-muted" />
              Guest Context Mode
            </span>
          )}

          {missingCount > 0 ? (
            <span className="inline-flex items-center gap-1.5 text-xs font-medium text-amber-800 bg-amber-50 border border-amber-200 px-3 py-1 rounded-full">
              <AlertCircle className="w-3.5 h-3.5 text-amber-600" />
              {missingCount} optional context {missingCount === 1 ? 'field' : 'fields'} unset — fill for tighter matching
            </span>
          ) : (
            <span className="text-xs font-semibold text-forest bg-emerald-50 border border-emerald-200 px-3 py-1 rounded-full">
              Full farm context active
            </span>
          )}
        </div>

        <div className="flex items-center gap-2">
          {isAuthenticated && profileSnapshot?.hasFarmProfile && (
            <button
              type="button"
              onClick={onSyncProfile}
              className="inline-flex items-center gap-1.5 text-xs font-bold px-3 py-1.5 rounded-xl bg-forest-lightSage hover:bg-forest-sage text-forest border border-forest-sage transition-colors cursor-pointer"
            >
              <RefreshCw className="w-3.5 h-3.5" />
              Sync from Profile
            </button>
          )}
          <button
            type="button"
            onClick={onResetContext}
            className="inline-flex items-center gap-1.5 text-xs font-semibold px-3 py-1.5 rounded-xl bg-[#F8FAF7] hover:bg-stone-100 text-surface-charcoal border border-emerald-900/10 transition-colors cursor-pointer"
          >
            <RotateCcw className="w-3.5 h-3.5 text-surface-muted" />
            Clear Context
          </button>
        </div>
      </div>

      {/* Crop Chips */}
      <div>
        <label className="block text-[11px] font-bold uppercase tracking-wider text-surface-muted mb-2">
          Current or Previous Crop (Used for Schemes &amp; Crop Rotation)
        </label>
        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={() => updateField('crop', '')}
            className={cn(
              'px-3.5 py-1.5 rounded-full text-xs font-bold border transition-all cursor-pointer',
              !context.crop
                ? 'bg-forest text-white border-forest shadow-xs'
                : 'bg-[#F8FAF7] text-surface-charcoal border-emerald-900/10 hover:border-forest/40'
            )}
          >
            All Crops
          </button>
          {filterOptions.crops.map((crop) => {
            const active = context.crop.toLowerCase() === crop.toLowerCase();
            return (
              <button
                key={crop}
                type="button"
                onClick={() => updateField('crop', active ? '' : crop)}
                className={cn(
                  'inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full text-xs font-bold border transition-all cursor-pointer',
                  active
                    ? 'bg-forest text-white border-forest shadow-xs'
                    : 'bg-[#F8FAF7] text-surface-charcoal border-emerald-900/10 hover:border-forest/40'
                )}
              >
                <CommodityIcon commodity={crop} size={15} />
                <span>{crop}</span>
              </button>
            );
          })}
        </div>
      </div>

      {/* Context Inputs Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-6 gap-3 pt-2 border-t border-emerald-900/10">
        {/* District */}
        <div>
          <label className="block text-[11px] font-bold uppercase tracking-wider text-surface-muted mb-1">
            District
          </label>
          <div className="relative">
            <MapPin className="w-3.5 h-3.5 text-forest absolute left-2.5 top-1/2 -translate-y-1/2 pointer-events-none" />
            <select
              aria-label="District"
              value={context.district}
              onChange={(e) => updateField('district', e.target.value)}
              className="w-full pl-8 pr-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest cursor-pointer"
            >
              <option value="">Not Specified</option>
              {filterOptions.districts.map((d) => (
                <option key={d} value={d}>
                  {d}
                </option>
              ))}
            </select>
          </div>
        </div>

        {/* Landholding */}
        <div>
          <label className="block text-[11px] font-bold uppercase tracking-wider text-surface-muted mb-1">
            Land Area (Acres)
          </label>
          <div className="relative">
            <Maximize2 className="w-3.5 h-3.5 text-forest absolute left-2.5 top-1/2 -translate-y-1/2 pointer-events-none" />
            <input
              aria-label="Land Area in Acres"
              type="number"
              min={0}
              step={0.25}
              placeholder="e.g. 2.5"
              value={context.landAreaAcres}
              onChange={(e) => updateField('landAreaAcres', e.target.value)}
              className="w-full pl-8 pr-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest"
            />
          </div>
        </div>

        {/* Farmer Category */}
        <div>
          <label className="block text-[11px] font-bold uppercase tracking-wider text-surface-muted mb-1">
            Farmer Category
          </label>
          <div className="relative">
            <Users className="w-3.5 h-3.5 text-forest absolute left-2.5 top-1/2 -translate-y-1/2 pointer-events-none" />
            <select
              aria-label="Farmer Category"
              value={context.farmerCategory}
              onChange={(e) => updateField('farmerCategory', e.target.value)}
              className="w-full pl-8 pr-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest cursor-pointer"
            >
              <option value="">Not Specified</option>
              {filterOptions.farmerCategories.map((cat) => (
                <option key={cat} value={cat}>
                  {FARMER_CATEGORY_LABELS[cat] || cat}
                </option>
              ))}
            </select>
          </div>
        </div>

        {/* Irrigation */}
        <div>
          <label className="block text-[11px] font-bold uppercase tracking-wider text-surface-muted mb-1">
            Irrigation
          </label>
          <div className="relative">
            <Droplets className="w-3.5 h-3.5 text-forest absolute left-2.5 top-1/2 -translate-y-1/2 pointer-events-none" />
            <select
              aria-label="Irrigation Type"
              value={context.irrigationType}
              onChange={(e) => updateField('irrigationType', e.target.value)}
              className="w-full pl-8 pr-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest cursor-pointer"
            >
              <option value="">Not Specified</option>
              {filterOptions.irrigationTypes.map((irr) => (
                <option key={irr} value={irr}>
                  {IRRIGATION_LABELS[irr] || irr}
                </option>
              ))}
            </select>
          </div>
        </div>

        {/* Soil Type */}
        <div>
          <label className="block text-[11px] font-bold uppercase tracking-wider text-surface-muted mb-1">
            Soil Type
          </label>
          <div className="relative">
            <Layers className="w-3.5 h-3.5 text-forest absolute left-2.5 top-1/2 -translate-y-1/2 pointer-events-none" />
            <select
              aria-label="Soil Type"
              value={context.soilType}
              onChange={(e) => updateField('soilType', e.target.value)}
              className="w-full pl-8 pr-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest cursor-pointer"
            >
              <option value="">Not Specified</option>
              {filterOptions.soilTypes.map((soil) => (
                <option key={soil} value={soil}>
                  {SOIL_LABELS[soil] || soil}
                </option>
              ))}
            </select>
          </div>
        </div>

        {/* Season */}
        <div>
          <label className="block text-[11px] font-bold uppercase tracking-wider text-surface-muted mb-1">
            Season
          </label>
          <div className="relative">
            <Calendar className="w-3.5 h-3.5 text-forest absolute left-2.5 top-1/2 -translate-y-1/2 pointer-events-none" />
            <select
              aria-label="Cropping Season"
              value={context.season}
              onChange={(e) => updateField('season', e.target.value)}
              className="w-full pl-8 pr-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl text-xs font-semibold text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest cursor-pointer"
            >
              <option value="">Not Specified</option>
              {filterOptions.seasons.map((season) => (
                <option key={season} value={season}>
                  {SEASON_LABELS[season] || season}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>
    </div>
  );
};
