import React, { useState, useEffect, useCallback } from 'react';
import { Landmark, Sprout, ShieldCheck } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { Tabs, type TabItem } from '../components/ui/Tabs';
import { FarmContextBar } from '../components/schemes-insights/FarmContextBar';
import { schemesInsightsService } from '../services/schemesInsightsService';
import type {
  FarmContextState,
  FarmerContextSnapshot,
  SchemeFilterOptions,
} from '../types/schemesInsights';

const EMPTY_CONTEXT: FarmContextState = {
  district: '',
  landAreaAcres: '',
  farmerCategory: '',
  irrigationType: '',
  soilType: '',
  season: '',
  crop: '',
};

const DEFAULT_FILTER_OPTIONS: SchemeFilterOptions = {
  levels: ['CENTRAL', 'STATE'],
  categories: ['INCOME_SUPPORT', 'CROP_INSURANCE', 'IRRIGATION', 'SOIL_HEALTH', 'CREDIT', 'HORTICULTURE', 'MARKET_LINKAGE'],
  statuses: ['ACTIVE', 'UNDER_REVIEW', 'INACTIVE', 'UNKNOWN'],
  districts: ['Kolar', 'Bengaluru Rural', 'Bengaluru Urban', 'Chikkaballapura', 'Dharwad', 'Hassan', 'Belagavi', 'Mysuru', 'Tumakuru', 'Mandya'],
  crops: ['Tomato', 'Onion', 'Potato', 'Green Chilli', 'Brinjal'],
  soilTypes: ['RED_LOAM', 'BLACK_COTTON', 'LATERITE', 'ALLUVIAL'],
  irrigationTypes: ['RAINFED', 'DRIP', 'BOREWELL', 'CANAL'],
  farmerCategories: ['SMALL_MARGINAL', 'MEDIUM_LARGE', 'TENANT', 'FPO_MEMBER'],
  seasons: ['KHARIF', 'RABI', 'ZAID'],
};

export const SchemesInsightsPage: React.FC = () => {
  const { isAuthenticated } = useAuth();

  const [activeTab, setActiveTab] = useState<'schemes' | 'insights'>('schemes');
  const [filterOptions, setFilterOptions] = useState<SchemeFilterOptions>(DEFAULT_FILTER_OPTIONS);
  const [profileSnapshot, setProfileSnapshot] = useState<FarmerContextSnapshot | null>(null);
  const [context, setContext] = useState<FarmContextState>(EMPTY_CONTEXT);

  const applyProfileToContext = useCallback((snapshot: FarmerContextSnapshot) => {
    setContext((prev) => ({
      ...prev,
      district: snapshot.district || prev.district,
      landAreaAcres:
        snapshot.landAreaAcres !== null && snapshot.landAreaAcres !== undefined
          ? String(snapshot.landAreaAcres)
          : prev.landAreaAcres,
      farmerCategory:
        snapshot.landAreaAcres !== null && snapshot.landAreaAcres !== undefined && !prev.farmerCategory
          ? snapshot.landAreaAcres <= 5
            ? 'SMALL_MARGINAL'
            : 'MEDIUM_LARGE'
          : prev.farmerCategory,
    }));
  }, []);

  useEffect(() => {
    window.scrollTo({ top: 0, behavior: 'instant' });
    let cancelled = false;

    schemesInsightsService
      .getFilterOptions()
      .then((opts) => {
        if (!cancelled) setFilterOptions(opts);
      })
      .catch((err) => {
        console.warn('Could not load remote filter options, using defaults:', err);
      });

    if (isAuthenticated) {
      schemesInsightsService
        .getProfileContext()
        .then((snapshot) => {
          if (!cancelled) {
            setProfileSnapshot(snapshot);
            if (snapshot.hasFarmProfile) {
              applyProfileToContext(snapshot);
            }
          }
        })
        .catch((err) => {
          console.warn('Profile context sync skipped:', err);
        });
    } else {
      setProfileSnapshot(null);
    }

    return () => {
      cancelled = true;
    };
  }, [isAuthenticated, applyProfileToContext]);

  const handleSyncProfile = () => {
    if (profileSnapshot?.hasFarmProfile) {
      applyProfileToContext(profileSnapshot);
    }
  };

  const tabs: TabItem[] = [
    {
      id: 'schemes',
      label: 'Government Schemes',
      icon: <Landmark className="w-4 h-4" />,
    },
    {
      id: 'insights',
      label: 'Insights & Crop Rotation',
      icon: <Sprout className="w-4 h-4" />,
    },
  ];

  return (
    <div className="w-full min-h-screen bg-[#EDF5F0] pt-28 pb-20 px-4 sm:px-6 lg:px-8">
      <div className="max-w-7xl mx-auto space-y-6">
        {/* Hero Header */}
        <div className="bg-white border border-emerald-900/10 rounded-3xl p-6 sm:p-8 shadow-sm">
          <div className="flex flex-wrap items-center justify-between gap-4">
            <div className="space-y-2 max-w-3xl">
              <div className="inline-flex items-center gap-2 bg-forest-lightSage text-forest text-xs font-bold px-3 py-1 rounded-full border border-forest-sage">
                <ShieldCheck className="w-3.5 h-3.5 text-forest" />
                <span>Sourced Public Schemes &amp; ICAR Agronomy Guidance</span>
              </div>
              <h1 className="text-2xl sm:text-3xl font-extrabold text-surface-darkCharcoal tracking-tight">
                Government Schemes &amp; Agricultural Insights
              </h1>
              <p className="text-xs sm:text-sm text-surface-muted leading-relaxed">
                Explore Karnataka and Central agricultural subsidies with transparent potential-eligibility checks, paired with ICAR and UAS Bengaluru crop rotation and disease-management insights tailored to your farm context.
              </p>
            </div>
          </div>

          <div className="mt-5 pt-4 border-t border-emerald-900/10 flex flex-wrap items-center justify-between gap-3">
            <Tabs
              tabs={tabs}
              activeTab={activeTab}
              onTabChange={(id) => setActiveTab(id as 'schemes' | 'insights')}
              layoutId="schemes-insights-tabs"
            />
            <span className="text-xs text-surface-muted">
              Every record carries an official portal or research source and verification date.
            </span>
          </div>
        </div>

        {/* Shared Interactive Farm Context Bar */}
        <FarmContextBar
          context={context}
          filterOptions={filterOptions}
          profileSnapshot={profileSnapshot}
          isAuthenticated={isAuthenticated}
          onChangeContext={setContext}
          onSyncProfile={handleSyncProfile}
          onResetContext={() => setContext(EMPTY_CONTEXT)}
        />

        {/* Tab Views (Populated in Tasks 6 & 7) */}
        {activeTab === 'schemes' ? (
          <div className="bg-white border border-emerald-900/10 rounded-3xl p-8 text-center text-sm text-surface-muted">
            Loading Government Schemes module...
          </div>
        ) : (
          <div className="bg-white border border-emerald-900/10 rounded-3xl p-8 text-center text-sm text-surface-muted">
            Loading Agricultural Insights &amp; Crop Rotation module...
          </div>
        )}
      </div>
    </div>
  );
};
