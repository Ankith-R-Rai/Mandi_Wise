import React, { useState, useEffect } from 'react';
import { MapPin, User, Plus, Trash2, CheckCircle2, Loader2, Save } from 'lucide-react';
import type { Farm, FarmerProfile } from '../../types/auth';
import { farmerService } from '../../services/farmerService';
import { schemesInsightsService } from '../../services/schemesInsightsService';
import { useLanguage } from '../../context/LanguageContext';

interface ProfileFarmManagerProps {
  profile: FarmerProfile;
  farms: Farm[];
  totalLandAreaAcres: number;
  onUpdated: () => Promise<void>;
}

const DEFAULT_DISTRICTS = [
  'Bagalkot',
  'Ballari',
  'Belagavi',
  'Bengaluru Rural',
  'Bengaluru Urban',
  'Bidar',
  'Chamarajanagar',
  'Chikkaballapura',
  'Chikkamagaluru',
  'Chitradurga',
  'Dakshina Kannada',
  'Davanagere',
  'Dharwad',
  'Gadag',
  'Hassan',
  'Haveri',
  'Kalaburagi',
  'Kodagu',
  'Kolar',
  'Koppal',
  'Mandya',
  'Mysuru',
  'Raichur',
  'Ramanagara',
  'Shivamogga',
  'Tumakuru',
  'Udupi',
  'Uttara Kannada',
  'Vijayanagara',
  'Vijayapura',
  'Yadgir',
];

export const ProfileFarmManager: React.FC<ProfileFarmManagerProps> = ({
  profile,
  farms,
  totalLandAreaAcres,
  onUpdated,
}) => {
  const { setLang } = useLanguage();
  const [districts, setDistricts] = useState<string[]>(DEFAULT_DISTRICTS);

  // Profile form state
  const [district, setDistrict] = useState<string>(profile.district || '');
  const [taluk, setTaluk] = useState<string>(profile.taluk || '');
  const [village, setVillage] = useState<string>(profile.village || '');
  const [preferredLanguage, setPreferredLanguage] = useState<string>(
    (profile.preferredLanguage || 'EN').toUpperCase()
  );
  const [savingProfile, setSavingProfile] = useState<boolean>(false);
  const [profileSuccess, setProfileSuccess] = useState<string | null>(null);
  const [profileError, setProfileError] = useState<string | null>(null);

  // Add Farm form state
  const [showAddFarm, setShowAddFarm] = useState<boolean>(false);
  const [farmName, setFarmName] = useState<string>('');
  const [farmDistrict, setFarmDistrict] = useState<string>(profile.district || 'Kolar');
  const [farmTaluk, setFarmTaluk] = useState<string>('');
  const [landArea, setLandArea] = useState<string>('2.0');
  const [landAreaUnit, setLandAreaUnit] = useState<string>('ACRES');
  const [savingFarm, setSavingFarm] = useState<boolean>(false);
  const [deletingFarmId, setDeletingFarmId] = useState<string | null>(null);
  const [confirmDeleteId, setConfirmDeleteId] = useState<string | null>(null);
  const [farmError, setFarmError] = useState<string | null>(null);

  useEffect(() => {
    setDistrict(profile.district || '');
    setTaluk(profile.taluk || '');
    setVillage(profile.village || '');
    setPreferredLanguage((profile.preferredLanguage || 'EN').toUpperCase());
    if (profile.district) {
      setFarmDistrict(profile.district);
    }
  }, [profile]);

  useEffect(() => {
    schemesInsightsService
      .getFilterOptions()
      .then((opts) => {
        if (opts.districts && opts.districts.length > 0) {
          setDistricts([...opts.districts].sort());
        }
      })
      .catch(() => {});
  }, []);

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setSavingProfile(true);
    setProfileSuccess(null);
    setProfileError(null);
    try {
      await farmerService.updateProfile({
        district: district.trim(),
        taluk: taluk.trim() || undefined,
        village: village.trim() || undefined,
        preferredLanguage: preferredLanguage.toUpperCase(),
      });
      setLang(preferredLanguage.toUpperCase() === 'KN' ? 'KN' : 'EN');
      await onUpdated();
      setProfileSuccess('Profile saved and dashboard synced.');
    } catch (err: any) {
      setProfileError(err.message || 'Unable to update profile.');
    } finally {
      setSavingProfile(false);
    }
  };

  const handleAddFarm = async (e: React.FormEvent) => {
    e.preventDefault();
    setFarmError(null);
    const parsedArea = Number(landArea);
    if (!farmDistrict.trim() || Number.isNaN(parsedArea) || parsedArea <= 0) {
      setFarmError('Enter a valid district and positive land area.');
      return;
    }

    setSavingFarm(true);
    try {
      await farmerService.createFarm({
        farmName: farmName.trim() || `${farmDistrict} Farm`,
        district: farmDistrict,
        taluk: farmTaluk.trim() || undefined,
        landArea: parsedArea,
        landAreaUnit,
      });
      setFarmName('');
      setFarmTaluk('');
      setLandArea('2.0');
      setShowAddFarm(false);
      await onUpdated();
    } catch (err: any) {
      setFarmError(err.message || 'Unable to add farm.');
    } finally {
      setSavingFarm(false);
    }
  };

  const handleDeleteFarm = async (farmId: string) => {
    setDeletingFarmId(farmId);
    setFarmError(null);
    try {
      await farmerService.deleteFarm(farmId);
      await onUpdated();
    } catch (err: any) {
      setFarmError(err.message || 'Unable to remove farm.');
    } finally {
      setDeletingFarmId(null);
    }
  };

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
      {/* Farmer Profile Settings */}
      <form
        onSubmit={handleSaveProfile}
        className="lg:col-span-5 bg-white border border-emerald-900/10 rounded-3xl p-5 sm:p-6 shadow-xs space-y-4"
      >
        <div className="flex items-center gap-2.5 pb-3 border-b border-emerald-900/10">
          <div className="p-2 rounded-xl bg-forest-lightSage text-forest border border-forest-sage">
            <User className="w-4 h-4" />
          </div>
          <div>
            <h3 className="text-base font-extrabold text-surface-darkCharcoal">Farmer Profile</h3>
            <p className="text-xs text-surface-muted">{profile.email}</p>
          </div>
        </div>

        <div className="space-y-3 text-xs">
          <div>
            <label className="block font-bold text-surface-darkCharcoal mb-1">Home District (Karnataka)</label>
            <select
              value={district}
              onChange={(e) => setDistrict(e.target.value)}
              className="w-full px-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl font-semibold text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest cursor-pointer"
            >
              <option value="">Select District</option>
              {districts.map((d) => (
                <option key={d} value={d}>
                  {d}
                </option>
              ))}
            </select>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label className="block font-bold text-surface-darkCharcoal mb-1">Taluk</label>
              <input
                type="text"
                value={taluk}
                onChange={(e) => setTaluk(e.target.value)}
                placeholder="e.g. Malur"
                className="w-full px-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl font-medium text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest"
              />
            </div>
            <div>
              <label className="block font-bold text-surface-darkCharcoal mb-1">Village</label>
              <input
                type="text"
                value={village}
                onChange={(e) => setVillage(e.target.value)}
                placeholder="Optional village"
                className="w-full px-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl font-medium text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest"
              />
            </div>
          </div>

          <div>
            <label className="block font-bold text-surface-darkCharcoal mb-1">Preferred Language</label>
            <select
              value={preferredLanguage}
              onChange={(e) => setPreferredLanguage(e.target.value)}
              className="w-full px-3 py-2 bg-[#F8FAF7] border border-emerald-900/10 rounded-xl font-semibold text-surface-darkCharcoal outline-none focus:ring-2 focus:ring-forest cursor-pointer"
            >
              <option value="EN">English (EN)</option>
              <option value="KN">Kannada (KN)</option>
            </select>
          </div>
        </div>

        {profileSuccess && (
          <div className="flex items-center gap-1.5 text-xs font-semibold text-forest bg-forest-lightSage px-3 py-2 rounded-xl border border-forest-sage">
            <CheckCircle2 className="w-4 h-4 shrink-0" />
            <span>{profileSuccess}</span>
          </div>
        )}

        {profileError && (
          <div className="text-xs font-semibold text-red-800 bg-red-50 px-3 py-2 rounded-xl border border-red-200">
            {profileError}
          </div>
        )}

        <button
          type="submit"
          disabled={savingProfile}
          className="w-full inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl bg-forest hover:bg-forest-deep text-white text-xs font-bold transition-colors disabled:opacity-60 cursor-pointer"
        >
          {savingProfile ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />}
          <span>{savingProfile ? 'Saving Profile...' : 'Save Profile'}</span>
        </button>
      </form>

      {/* Saved Farms Manager */}
      <div className="lg:col-span-7 bg-white border border-emerald-900/10 rounded-3xl p-5 sm:p-6 shadow-xs space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2 pb-3 border-b border-emerald-900/10">
          <div className="flex items-center gap-2.5">
            <div className="p-2 rounded-xl bg-forest-lightSage text-forest border border-forest-sage">
              <MapPin className="w-4 h-4" />
            </div>
            <div>
              <h3 className="text-base font-extrabold text-surface-darkCharcoal">Saved Farms</h3>
              <p className="text-xs text-surface-muted">
                Total Registered Area: <strong className="text-forest">{totalLandAreaAcres} acres</strong>
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={() => setShowAddFarm(!showAddFarm)}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl bg-forest-lightSage text-forest border border-forest-sage text-xs font-bold hover:bg-forest hover:text-white transition-colors cursor-pointer"
          >
            <Plus className="w-3.5 h-3.5" />
            <span>{showAddFarm ? 'Cancel' : 'Add Farm'}</span>
          </button>
        </div>

        {farmError && (
          <div className="p-3 rounded-xl bg-red-50 border border-red-200 text-xs text-red-800">{farmError}</div>
        )}

        {showAddFarm && (
          <form
            onSubmit={handleAddFarm}
            className="p-4 rounded-2xl bg-[#EDF5F0] border border-forest-sage/60 space-y-3 text-xs"
          >
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <div>
                <label className="block font-bold text-surface-darkCharcoal mb-1">Farm Name</label>
                <input
                  type="text"
                  value={farmName}
                  onChange={(e) => setFarmName(e.target.value)}
                  placeholder="e.g. Kolar Tomato Block"
                  className="w-full px-3 py-2 bg-white border border-emerald-900/10 rounded-xl font-medium text-surface-darkCharcoal"
                />
              </div>
              <div>
                <label className="block font-bold text-surface-darkCharcoal mb-1">District</label>
                <select
                  value={farmDistrict}
                  onChange={(e) => setFarmDistrict(e.target.value)}
                  className="w-full px-3 py-2 bg-white border border-emerald-900/10 rounded-xl font-semibold text-surface-darkCharcoal cursor-pointer"
                >
                  {districts.map((d) => (
                    <option key={d} value={d}>
                      {d}
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label className="block font-bold text-surface-darkCharcoal mb-1">Taluk (Optional)</label>
                <input
                  type="text"
                  value={farmTaluk}
                  onChange={(e) => setFarmTaluk(e.target.value)}
                  placeholder="e.g. Malur"
                  className="w-full px-3 py-2 bg-white border border-emerald-900/10 rounded-xl font-medium text-surface-darkCharcoal"
                />
              </div>
              <div className="grid grid-cols-2 gap-2">
                <div>
                  <label className="block font-bold text-surface-darkCharcoal mb-1">Land Area</label>
                  <input
                    type="number"
                    min="0.01"
                    step="0.01"
                    value={landArea}
                    onChange={(e) => setLandArea(e.target.value)}
                    className="w-full px-3 py-2 bg-white border border-emerald-900/10 rounded-xl font-semibold text-surface-darkCharcoal"
                  />
                </div>
                <div>
                  <label className="block font-bold text-surface-darkCharcoal mb-1">Unit</label>
                  <select
                    value={landAreaUnit}
                    onChange={(e) => setLandAreaUnit(e.target.value)}
                    className="w-full px-2.5 py-2 bg-white border border-emerald-900/10 rounded-xl font-semibold text-surface-darkCharcoal cursor-pointer"
                  >
                    <option value="ACRES">Acres</option>
                    <option value="HECTARES">Hectares</option>
                    <option value="GUNTAS">Guntas</option>
                  </select>
                </div>
              </div>
            </div>
            <div className="flex justify-end">
              <button
                type="submit"
                disabled={savingFarm}
                className="px-4 py-2 rounded-xl bg-forest text-white text-xs font-bold hover:bg-forest-deep inline-flex items-center gap-1.5 cursor-pointer"
              >
                {savingFarm && <Loader2 className="w-3.5 h-3.5 animate-spin" />}
                <span>{savingFarm ? 'Adding Farm...' : 'Save Farm'}</span>
              </button>
            </div>
          </form>
        )}

        {farms.length === 0 ? (
          <div className="p-6 rounded-2xl bg-[#F8FAF7] border border-dashed border-emerald-900/20 text-center space-y-2">
            <p className="text-sm font-bold text-surface-darkCharcoal">No Farms Registered Yet</p>
            <p className="text-xs text-surface-muted max-w-md mx-auto">
              Add your farm location and acreage to auto-sync Schemes Eligibility, Next-Crop Profit totals, Weather, and Mandi Recommendations.
            </p>
          </div>
        ) : (
          <div className="space-y-2.5">
            {farms.map((farm) => (
              <div
                key={farm.id}
                className="p-3.5 rounded-2xl bg-[#F8FAF7] border border-emerald-900/10 flex items-center justify-between gap-3"
              >
                <div className="min-w-0">
                  <p className="text-xs font-extrabold text-surface-darkCharcoal truncate">
                    {farm.farmName || `${farm.district} Farm`}
                  </p>
                  <p className="text-[11px] text-surface-muted">
                    {farm.district}
                    {farm.taluk ? `, ${farm.taluk}` : ''} | {farm.landArea} {farm.landAreaUnit || 'ACRES'}
                  </p>
                </div>
                {confirmDeleteId === farm.id ? (
                  <div className="flex items-center gap-1.5 shrink-0">
                    <button
                      type="button"
                      disabled={deletingFarmId === farm.id}
                      onClick={() => handleDeleteFarm(farm.id)}
                      className="px-2.5 py-1 rounded-lg bg-semantic-error text-white text-[11px] font-bold hover:opacity-90 cursor-pointer"
                    >
                      {deletingFarmId === farm.id ? 'Removing...' : 'Confirm'}
                    </button>
                    <button
                      type="button"
                      onClick={() => setConfirmDeleteId(null)}
                      className="px-2 py-1 rounded-lg bg-white border border-emerald-900/15 text-[11px] font-semibold text-surface-charcoal cursor-pointer"
                    >
                      Cancel
                    </button>
                  </div>
                ) : (
                  <button
                    type="button"
                    disabled={deletingFarmId === farm.id}
                    onClick={() => setConfirmDeleteId(farm.id)}
                    className="p-2 rounded-xl text-surface-muted hover:text-semantic-error hover:bg-red-50 transition-colors cursor-pointer"
                    aria-label="Remove farm"
                    title="Remove farm"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
