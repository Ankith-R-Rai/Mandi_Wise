import React, { useState, useEffect, useCallback } from 'react';
import {
  LayoutDashboard,
  MapPin,
  Calculator,
  Route,
  Camera,
  Landmark,
  TrendingUp,
  LogIn,
  ShieldCheck,
  RefreshCw,
} from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { dashboardService } from '../services/dashboardService';
import type { FarmerDashboardData } from '../types/dashboard';
import { DistrictPulsePanel } from '../components/dashboard/DistrictPulsePanel';
import { ActivityHistoryPanel } from '../components/dashboard/ActivityHistoryPanel';
import { ProfileFarmManager } from '../components/dashboard/ProfileFarmManager';
import { Skeleton } from '../components/ui/Skeleton';
import { EmptyState } from '../components/ui/EmptyState';

export const FarmerDashboardPage: React.FC = () => {
  const { isAuthenticated, user } = useAuth();
  const navigate = useNavigate();

  const [data, setData] = useState<FarmerDashboardData | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [refreshing, setRefreshing] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);

  const loadDashboard = useCallback(async () => {
    if (!isAuthenticated) {
      setLoading(false);
      return;
    }
    if (data === null) {
      setLoading(true);
    } else {
      setRefreshing(true);
    }
    setError(null);
    try {
      const res = await dashboardService.getDashboard();
      setData(res);
    } catch (err: any) {
      setError(err.message || 'Unable to load your farmer dashboard.');
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, [isAuthenticated, data]);

  useEffect(() => {
    window.scrollTo({ top: 0, behavior: 'instant' });
    loadDashboard();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isAuthenticated]);

  if (!isAuthenticated) {
    return (
      <div className="w-full min-h-screen bg-[#EDF5F0] pt-28 pb-20 px-4 sm:px-6 lg:px-8">
        <div className="max-w-3xl mx-auto">
          <EmptyState
            icon={<LogIn className="w-7 h-7" />}
            title="Sign In to View Your Farmer Dashboard"
            description="Your saved farms, mandi earnings history, AgriVision scans, and personalized scheme counts are stored privately under your farmer account."
            action={
              <button
                type="button"
                onClick={() => navigate('/')}
                className="px-5 py-2.5 rounded-xl bg-forest text-white text-xs font-bold hover:bg-forest-deep cursor-pointer"
              >
                Return to Home
              </button>
            }
          />
        </div>
      </div>
    );
  }

  const districtQuery = data?.activeDistrict ? `?district=${encodeURIComponent(data.activeDistrict)}` : '';
  const originQuery = data?.activeDistrict ? `?origin=${encodeURIComponent(data.activeDistrict)}` : '';

  return (
    <div className="w-full min-h-screen bg-[#EDF5F0] pt-28 pb-20 px-4 sm:px-6 lg:px-8">
      <div className="max-w-7xl mx-auto space-y-6">
        {/* Top Greeting & Integrated Quick Launchpad */}
        <div className="bg-white border border-emerald-900/10 rounded-3xl p-6 sm:p-8 shadow-sm space-y-5">
          <div className="flex flex-wrap items-start justify-between gap-4">
            <div className="space-y-1.5">
              <span className="inline-flex items-center gap-1.5 text-[11px] font-bold uppercase tracking-wider text-forest bg-forest-lightSage px-3 py-1 rounded-full border border-forest-sage">
                <LayoutDashboard className="w-3.5 h-3.5" />
                Unified Farmer Command Center
              </span>
              <h1 className="text-2xl sm:text-3xl font-extrabold text-surface-darkCharcoal tracking-tight">
                Welcome back, {data?.profile.fullName || user?.fullName || 'Farmer'}
              </h1>
              <div className="flex flex-wrap items-center gap-3 text-xs text-surface-muted">
                <span className="inline-flex items-center gap-1 font-semibold text-surface-charcoal">
                  <MapPin className="w-3.5 h-3.5 text-forest" />
                  {data?.activeDistrict ? `${data.activeDistrict}, Karnataka` : 'Karnataka (Set district below)'}
                </span>
                {data && (
                  <span>
                    Registered Land: <strong className="text-forest">{data.totalLandAreaAcres} acres</strong> ({data.farms.length}{' '}
                    {data.farms.length === 1 ? 'farm' : 'farms'})
                  </span>
                )}
              </div>
            </div>

            <button
              type="button"
              onClick={loadDashboard}
              disabled={refreshing}
              className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl bg-[#F8FAF7] border border-emerald-900/10 text-xs font-bold text-surface-darkCharcoal hover:border-forest/40 disabled:opacity-60 cursor-pointer"
            >
              <RefreshCw className={`w-3.5 h-3.5 text-forest ${refreshing ? 'animate-spin' : ''}`} />
              <span>{refreshing ? 'Refreshing...' : 'Refresh'}</span>
            </button>
          </div>

          {/* 1-Click Prefilled Module Launchers */}
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-3 pt-2 border-t border-emerald-900/10">
            <button
              type="button"
              onClick={() => navigate(`/recommendations${districtQuery}`)}
              className="p-3 rounded-2xl bg-[#F8FAF7] hover:bg-forest-lightSage/60 border border-emerald-900/10 text-left transition-colors cursor-pointer group"
            >
              <Calculator className="w-4 h-4 text-forest mb-1.5" />
              <span className="text-xs font-extrabold text-surface-darkCharcoal block">Compare Mandis</span>
              <span className="text-[10px] text-surface-muted">Net earnings &amp; freight</span>
            </button>

            <button
              type="button"
              onClick={() => navigate(`/buyers${originQuery}`)}
              className="p-3 rounded-2xl bg-[#F8FAF7] hover:bg-forest-lightSage/60 border border-emerald-900/10 text-left transition-colors cursor-pointer group"
            >
              <Route className="w-4 h-4 text-forest mb-1.5" />
              <span className="text-xs font-extrabold text-surface-darkCharcoal block">En-Route Buyers</span>
              <span className="text-[10px] text-surface-muted">Highway split deals</span>
            </button>

            <button
              type="button"
              onClick={() => navigate('/quality-assessment')}
              className="p-3 rounded-2xl bg-[#F8FAF7] hover:bg-forest-lightSage/60 border border-emerald-900/10 text-left transition-colors cursor-pointer group"
            >
              <Camera className="w-4 h-4 text-forest mb-1.5" />
              <span className="text-xs font-extrabold text-surface-darkCharcoal block">AgriVision Scan</span>
              <span className="text-[10px] text-surface-muted">Visual grade &amp; defects</span>
            </button>

            <button
              type="button"
              onClick={() => navigate('/price-trends')}
              className="p-3 rounded-2xl bg-[#F8FAF7] hover:bg-forest-lightSage/60 border border-emerald-900/10 text-left transition-colors cursor-pointer group"
            >
              <TrendingUp className="w-4 h-4 text-forest mb-1.5" />
              <span className="text-xs font-extrabold text-surface-darkCharcoal block">Price Trends</span>
              <span className="text-[10px] text-surface-muted">90-day mandi charts</span>
            </button>

            <button
              type="button"
              onClick={() => navigate('/schemes-insights')}
              className="p-3 rounded-2xl bg-[#F8FAF7] hover:bg-forest-lightSage/60 border border-emerald-900/10 text-left transition-colors cursor-pointer group"
            >
              <Landmark className="w-4 h-4 text-forest mb-1.5" />
              <span className="text-xs font-extrabold text-surface-darkCharcoal block">Schemes &amp; Crops</span>
              <span className="text-[10px] text-surface-muted">Subsidies &amp; next crop</span>
            </button>
          </div>
        </div>

        {/* Main Content */}
        {loading ? (
          <div className="space-y-6">
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">
              <Skeleton variant="card" className="h-52" />
              <Skeleton variant="card" className="h-52" />
              <Skeleton variant="card" className="h-52" />
            </div>
            <Skeleton variant="card" className="h-64" />
          </div>
        ) : error ? (
          <EmptyState
            icon={<LayoutDashboard className="w-6 h-6 text-semantic-error" />}
            title="Unable to Load Dashboard"
            description={error}
            action={
              <button
                type="button"
                onClick={loadDashboard}
                className="px-4 py-2 rounded-xl bg-forest text-white text-xs font-bold cursor-pointer"
              >
                Retry
              </button>
            }
          />
        ) : data ? (
          <>
            <DistrictPulsePanel data={data} />

            <ActivityHistoryPanel
              recommendations={data.recentRecommendations}
              qualityChecks={data.recentQualityChecks}
              activeDistrict={data.activeDistrict}
            />

            <ProfileFarmManager
              profile={data.profile}
              farms={data.farms}
              totalLandAreaAcres={data.totalLandAreaAcres}
              onUpdated={loadDashboard}
            />

            <div className="flex items-start gap-2.5 p-4 rounded-2xl bg-white border border-emerald-900/10 text-xs text-surface-muted">
              <ShieldCheck className="w-4 h-4 text-forest shrink-0 mt-0.5" />
              <span>{data.dataAttributionNote}</span>
            </div>
          </>
        ) : null}
      </div>
    </div>
  );
};
