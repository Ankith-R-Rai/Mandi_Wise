import React, { useState, useEffect, useCallback } from 'react';
import {
  Shield,
  Database,
  Store,
  Sprout,
  RefreshCw,
  ClipboardList,
  Plus,
  Loader2,
  CheckCircle2,
  AlertTriangle,
} from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import { adminService } from '../services/adminService';
import type { AdminCommodity, AdminMarket, AdminOverview } from '../types/admin';
import { Tabs, TabItem } from '../components/ui/Tabs';
import { Badge } from '../components/ui/Badge';
import { EmptyState } from '../components/ui/EmptyState';
import { Skeleton } from '../components/ui/Skeleton';

export const AdminDashboardPage: React.FC = () => {
  const { user, isAuthenticated } = useAuth();
  const { t } = useLanguage();
  const navigate = useNavigate();
  const isAdmin = Boolean(isAuthenticated && user?.roles?.includes('ROLE_ADMIN'));

  const [activeTab, setActiveTab] = useState<'ingestion' | 'catalog' | 'audit'>('ingestion');
  const [overview, setOverview] = useState<AdminOverview | null>(null);
  const [markets, setMarkets] = useState<AdminMarket[]>([]);
  const [commodities, setCommodities] = useState<AdminCommodity[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [syncing, setSyncing] = useState<boolean>(false);
  const [statusBanner, setStatusBanner] = useState<string | null>(null);
  const [errorBanner, setErrorBanner] = useState<string | null>(null);

  // Market create form
  const [marketName, setMarketName] = useState('');
  const [marketDistrict, setMarketDistrict] = useState('Kolar');
  const [marketAddress, setMarketAddress] = useState('');
  const [creatingMarket, setCreatingMarket] = useState(false);

  // Commodity create form
  const [commName, setCommName] = useState('');
  const [commKannada, setCommKannada] = useState('');
  const [commCategory, setCommCategory] = useState('Vegetables');
  const [creatingComm, setCreatingComm] = useState(false);

  const loadAll = useCallback(async () => {
    if (!isAdmin) {
      setLoading(false);
      return;
    }
    setErrorBanner(null);
    try {
      const [ov, mkts, comms] = await Promise.all([
        adminService.getOverview(),
        adminService.getMarkets(),
        adminService.getCommodities(),
      ]);
      setOverview(ov);
      setMarkets(mkts);
      setCommodities(comms);
    } catch (err: any) {
      setErrorBanner(err.message || 'Unable to load administration data.');
    } finally {
      setLoading(false);
    }
  }, [isAdmin]);

  useEffect(() => {
    window.scrollTo({ top: 0, behavior: 'instant' });
    loadAll();
  }, [loadAll]);

  if (!isAdmin) {
    return (
      <div className="w-full min-h-screen bg-[#EDF5F0] pt-28 pb-20 px-4 sm:px-6 lg:px-8">
        <div className="max-w-2xl mx-auto">
          <EmptyState
            icon={<Shield className="w-7 h-7 text-semantic-error" />}
            title="Administrator Access Required"
            description="This console is restricted to accounts with ROLE_ADMIN privileges."
            action={
              <button
                type="button"
                onClick={() => navigate('/')}
                className="px-4 py-2 rounded-xl bg-forest text-white text-xs font-bold cursor-pointer"
              >
                Return to Home
              </button>
            }
          />
        </div>
      </div>
    );
  }

  const handleSync = async () => {
    setSyncing(true);
    setStatusBanner(null);
    setErrorBanner(null);
    try {
      const res = await adminService.triggerCanonicalSync();
      setStatusBanner(`Canonical data sync completed (${res.recordsProcessed} records processed).`);
      await loadAll();
    } catch (err: any) {
      setErrorBanner(err.message || 'Canonical data sync failed.');
    } finally {
      setSyncing(false);
    }
  };

  const handleCreateMarket = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!marketName.trim() || !marketDistrict.trim()) return;
    setCreatingMarket(true);
    setStatusBanner(null);
    setErrorBanner(null);
    try {
      const created = await adminService.createMarket({
        name: marketName.trim(),
        district: marketDistrict.trim(),
        address: marketAddress.trim() || undefined,
      });
      setMarketName('');
      setMarketAddress('');
      setStatusBanner(`Created APMC Market: ${created.name} (${created.district}).`);
      await loadAll();
    } catch (err: any) {
      setErrorBanner(err.response?.data?.message || err.message || 'Could not create market.');
    } finally {
      setCreatingMarket(false);
    }
  };

  const handleToggleMarket = async (id: string) => {
    setStatusBanner(null);
    setErrorBanner(null);
    try {
      const updated = await adminService.toggleMarketStatus(id);
      setStatusBanner(`${updated.name} is now ${updated.active ? 'Active' : 'Inactive'}.`);
      await loadAll();
    } catch (err: any) {
      setErrorBanner(err.message || 'Unable to update market status.');
    }
  };

  const handleCreateCommodity = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!commName.trim()) return;
    setCreatingComm(true);
    setStatusBanner(null);
    setErrorBanner(null);
    try {
      const created = await adminService.createCommodity({
        name: commName.trim(),
        kannadaName: commKannada.trim() || undefined,
        category: commCategory.trim() || undefined,
      });
      setCommName('');
      setCommKannada('');
      setStatusBanner(`Added commodity: ${created.name}.`);
      await loadAll();
    } catch (err: any) {
      setErrorBanner(err.response?.data?.message || err.message || 'Could not create commodity.');
    } finally {
      setCreatingComm(false);
    }
  };

  const handleToggleCommodity = async (id: string) => {
    setStatusBanner(null);
    setErrorBanner(null);
    try {
      const updated = await adminService.toggleCommodityStatus(id);
      setStatusBanner(`${updated.name} is now ${updated.active ? 'Active' : 'Inactive'}.`);
      await loadAll();
    } catch (err: any) {
      setErrorBanner(err.message || 'Unable to update commodity status.');
    }
  };

  const tabs: TabItem[] = [
    { id: 'ingestion', label: 'Ingestion & Batch Logs', icon: <Database className="w-4 h-4" /> },
    { id: 'catalog', label: 'Markets & Commodities', icon: <Store className="w-4 h-4" /> },
    { id: 'audit', label: 'Admin Audit Log', icon: <ClipboardList className="w-4 h-4" /> },
  ];

  return (
    <div className="w-full min-h-screen bg-[#EDF5F0] pt-28 pb-20 px-4 sm:px-6 lg:px-8">
      <div className="max-w-7xl mx-auto space-y-6">
        {/* Header */}
        <div className="bg-white border border-emerald-900/10 rounded-3xl p-6 sm:p-8 shadow-sm flex flex-wrap items-center justify-between gap-4">
          <div>
            <span className="inline-flex items-center gap-1.5 text-[11px] font-bold uppercase tracking-wider text-forest bg-forest-lightSage px-3 py-1 rounded-full border border-forest-sage">
              <Shield className="w-3.5 h-3.5" />
              {t('admin.badge')}
            </span>
            <h1 className="text-2xl sm:text-3xl font-extrabold text-surface-darkCharcoal mt-2">
              {t('admin.title')}
            </h1>
            <p className="text-xs text-surface-muted mt-1">
              Signed in as <strong>{user?.email}</strong> — monitor real AGMARKNET batch runs, freshness, and catalog visibility.
            </p>
          </div>

          <button
            type="button"
            disabled={syncing}
            onClick={handleSync}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-forest hover:bg-forest-deep text-white text-xs font-bold shadow-xs disabled:opacity-60 cursor-pointer"
          >
            {syncing ? <Loader2 className="w-4 h-4 animate-spin" /> : <RefreshCw className="w-4 h-4" />}
            <span>{syncing ? t('admin.syncingBtn') : t('admin.syncBtn')}</span>
          </button>
        </div>

        {statusBanner && (
          <div className="flex items-center gap-2 p-3.5 rounded-2xl bg-forest-lightSage border border-forest-sage text-xs font-bold text-forest">
            <CheckCircle2 className="w-4 h-4 shrink-0" />
            <span>{statusBanner}</span>
          </div>
        )}
        {errorBanner && (
          <div className="flex items-center gap-2 p-3.5 rounded-2xl bg-red-50 border border-red-200 text-xs font-bold text-red-800">
            <AlertTriangle className="w-4 h-4 shrink-0" />
            <span>{errorBanner}</span>
          </div>
        )}

        {loading ? (
          <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
            {[1, 2, 3, 4].map((n) => (
              <Skeleton key={n} variant="card" className="h-28" />
            ))}
          </div>
        ) : overview ? (
          <>
            {/* Summary Metrics */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
              <div className="bg-white border border-emerald-900/10 rounded-2xl p-4 shadow-xs">
                <span className="text-[11px] font-bold uppercase text-surface-muted">Market Observations</span>
                <p className="text-2xl font-extrabold text-surface-darkCharcoal mt-1">
                  {overview.totalMarketObservations.toLocaleString('en-IN')}
                </p>
                <p className="text-[11px] text-surface-muted mt-1">
                  {overview.freshObservationsCount} Fresh | {overview.acceptableObservationsCount} Acceptable | {overview.staleObservationsCount} Stale
                </p>
              </div>
              <div className="bg-white border border-emerald-900/10 rounded-2xl p-4 shadow-xs">
                <span className="text-[11px] font-bold uppercase text-surface-muted">APMC Markets</span>
                <p className="text-2xl font-extrabold text-forest mt-1">
                  {overview.activeMarketsCount} / {overview.totalMarketsCount}
                </p>
                <p className="text-[11px] text-surface-muted mt-1">Active / Registered</p>
              </div>
              <div className="bg-white border border-emerald-900/10 rounded-2xl p-4 shadow-xs">
                <span className="text-[11px] font-bold uppercase text-surface-muted">Tracked Commodities</span>
                <p className="text-2xl font-extrabold text-forest mt-1">
                  {overview.activeCommoditiesCount} / {overview.totalCommoditiesCount}
                </p>
                <p className="text-[11px] text-surface-muted mt-1">Active / Registered</p>
              </div>
              <div className="bg-white border border-emerald-900/10 rounded-2xl p-4 shadow-xs">
                <span className="text-[11px] font-bold uppercase text-surface-muted">Batch &amp; Audit Events</span>
                <p className="text-2xl font-extrabold text-surface-darkCharcoal mt-1">
                  {overview.recentBatches.length} / {overview.recentAuditLogs.length}
                </p>
                <p className="text-[11px] text-surface-muted mt-1">Recent Batches / Audit Logs</p>
              </div>
            </div>

            <Tabs
              tabs={tabs}
              activeTab={activeTab}
              onTabChange={(id) => setActiveTab(id as 'ingestion' | 'catalog' | 'audit')}
            />

            {/* Tab 1: Ingestion & Batch Logs */}
            {activeTab === 'ingestion' && (
              <div className="bg-white border border-emerald-900/10 rounded-3xl p-5 sm:p-6 shadow-xs overflow-x-auto">
                <h2 className="text-base font-extrabold text-surface-darkCharcoal mb-4">
                  Recent Ingestion Batches
                </h2>
                {overview.recentBatches.length === 0 ? (
                  <p className="text-xs text-surface-muted">No ingestion batches recorded yet.</p>
                ) : (
                  <table className="w-full text-left text-xs">
                    <thead>
                      <tr className="border-b border-emerald-900/10 text-[11px] uppercase text-surface-muted">
                        <th className="py-2 pr-3">Source</th>
                        <th className="py-2 pr-3">Status</th>
                        <th className="py-2 pr-3">Processed</th>
                        <th className="py-2 pr-3">Accepted</th>
                        <th className="py-2 pr-3">Rejected</th>
                        <th className="py-2">Started At</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-emerald-900/10">
                      {overview.recentBatches.map((b) => (
                        <tr key={b.id}>
                          <td className="py-2.5 pr-3 font-bold text-surface-darkCharcoal">{b.dataSourceName}</td>
                          <td className="py-2.5 pr-3">
                            <Badge variant={b.batchStatus === 'COMPLETED' ? 'fresh' : 'stale'} size="sm">
                              {b.batchStatus}
                            </Badge>
                          </td>
                          <td className="py-2.5 pr-3 font-mono">{b.recordsProcessed}</td>
                          <td className="py-2.5 pr-3 font-mono text-forest font-bold">{b.recordsAccepted}</td>
                          <td className="py-2.5 pr-3 font-mono">{b.recordsRejected}</td>
                          <td className="py-2.5 text-surface-muted">
                            {new Date(b.startedAt).toLocaleString('en-IN')}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                )}
              </div>
            )}

            {/* Tab 2: Markets & Commodities Management */}
            {activeTab === 'catalog' && (
              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                {/* Markets Card */}
                <div className="bg-white border border-emerald-900/10 rounded-3xl p-5 sm:p-6 shadow-xs space-y-4">
                  <h2 className="text-base font-extrabold text-surface-darkCharcoal flex items-center gap-2">
                    <Store className="w-4 h-4 text-forest" />
                    <span>APMC Markets ({markets.length})</span>
                  </h2>

                  <form onSubmit={handleCreateMarket} className="p-3.5 rounded-2xl bg-[#EDF5F0] border border-forest-sage/60 space-y-2.5 text-xs">
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                      <input
                        type="text"
                        required
                        placeholder="Market Name (e.g. Srinivaspur APMC)"
                        value={marketName}
                        onChange={(e) => setMarketName(e.target.value)}
                        className="px-3 py-2 rounded-xl bg-white border border-emerald-900/10 font-medium"
                      />
                      <input
                        type="text"
                        required
                        placeholder="District (e.g. Kolar)"
                        value={marketDistrict}
                        onChange={(e) => setMarketDistrict(e.target.value)}
                        className="px-3 py-2 rounded-xl bg-white border border-emerald-900/10 font-medium"
                      />
                    </div>
                    <div className="flex gap-2">
                      <input
                        type="text"
                        placeholder="Address (Optional)"
                        value={marketAddress}
                        onChange={(e) => setMarketAddress(e.target.value)}
                        className="flex-1 px-3 py-2 rounded-xl bg-white border border-emerald-900/10 font-medium"
                      />
                      <button
                        type="submit"
                        disabled={creatingMarket}
                        className="px-4 py-2 rounded-xl bg-forest text-white font-bold inline-flex items-center gap-1 cursor-pointer"
                      >
                        <Plus className="w-3.5 h-3.5" />
                        <span>Add</span>
                      </button>
                    </div>
                  </form>

                  <div className="space-y-2 max-h-96 overflow-y-auto pr-1">
                    {markets.map((m) => (
                      <div
                        key={m.id}
                        className="p-3 rounded-2xl bg-[#F8FAF7] border border-emerald-900/10 flex items-center justify-between gap-2 text-xs"
                      >
                        <div className="min-w-0">
                          <p className="font-extrabold text-surface-darkCharcoal truncate">{m.name}</p>
                          <p className="text-[11px] text-surface-muted">{m.district}, {m.state}</p>
                        </div>
                        <button
                          type="button"
                          onClick={() => handleToggleMarket(m.id)}
                          className="cursor-pointer shrink-0"
                        >
                          <Badge variant={m.active ? 'fresh' : 'neutral'} size="sm">
                            {m.active ? 'Active' : 'Inactive'}
                          </Badge>
                        </button>
                      </div>
                    ))}
                  </div>
                </div>

                {/* Commodities Card */}
                <div className="bg-white border border-emerald-900/10 rounded-3xl p-5 sm:p-6 shadow-xs space-y-4">
                  <h2 className="text-base font-extrabold text-surface-darkCharcoal flex items-center gap-2">
                    <Sprout className="w-4 h-4 text-forest" />
                    <span>Commodities ({commodities.length})</span>
                  </h2>

                  <form onSubmit={handleCreateCommodity} className="p-3.5 rounded-2xl bg-[#EDF5F0] border border-forest-sage/60 space-y-2.5 text-xs">
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                      <input
                        type="text"
                        required
                        placeholder="Commodity Name (e.g. Garlic)"
                        value={commName}
                        onChange={(e) => setCommName(e.target.value)}
                        className="px-3 py-2 rounded-xl bg-white border border-emerald-900/10 font-medium"
                      />
                      <input
                        type="text"
                        placeholder="Kannada Name (Optional)"
                        value={commKannada}
                        onChange={(e) => setCommKannada(e.target.value)}
                        className="px-3 py-2 rounded-xl bg-white border border-emerald-900/10 font-medium"
                      />
                    </div>
                    <div className="flex gap-2">
                      <input
                        type="text"
                        placeholder="Category (e.g. Vegetables)"
                        value={commCategory}
                        onChange={(e) => setCommCategory(e.target.value)}
                        className="flex-1 px-3 py-2 rounded-xl bg-white border border-emerald-900/10 font-medium"
                      />
                      <button
                        type="submit"
                        disabled={creatingComm}
                        className="px-4 py-2 rounded-xl bg-forest text-white font-bold inline-flex items-center gap-1 cursor-pointer"
                      >
                        <Plus className="w-3.5 h-3.5" />
                        <span>Add</span>
                      </button>
                    </div>
                  </form>

                  <div className="space-y-2 max-h-96 overflow-y-auto pr-1">
                    {commodities.map((c) => (
                      <div
                        key={c.id}
                        className="p-3 rounded-2xl bg-[#F8FAF7] border border-emerald-900/10 flex items-center justify-between gap-2 text-xs"
                      >
                        <div className="min-w-0">
                          <p className="font-extrabold text-surface-darkCharcoal truncate">
                            {c.name} {c.kannadaName ? `(${c.kannadaName})` : ''}
                          </p>
                          <p className="text-[11px] text-surface-muted">
                            {c.category || 'General'} | Unit: {c.standardUnit}
                          </p>
                        </div>
                        <button
                          type="button"
                          onClick={() => handleToggleCommodity(c.id)}
                          className="cursor-pointer shrink-0"
                        >
                          <Badge variant={c.active ? 'fresh' : 'neutral'} size="sm">
                            {c.active ? 'Active' : 'Inactive'}
                          </Badge>
                        </button>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            )}

            {/* Tab 3: Admin Audit Log */}
            {activeTab === 'audit' && (
              <div className="bg-white border border-emerald-900/10 rounded-3xl p-5 sm:p-6 shadow-xs space-y-3">
                <h2 className="text-base font-extrabold text-surface-darkCharcoal">
                  Administrative Audit Trail
                </h2>
                {overview.recentAuditLogs.length === 0 ? (
                  <p className="text-xs text-surface-muted">No administrative actions recorded yet.</p>
                ) : (
                  <div className="space-y-2">
                    {overview.recentAuditLogs.map((log) => (
                      <div
                        key={log.id}
                        className="p-3.5 rounded-2xl bg-[#F8FAF7] border border-emerald-900/10 flex flex-wrap items-center justify-between gap-2 text-xs"
                      >
                        <div className="space-y-0.5">
                          <div className="flex items-center gap-2">
                            <Badge variant="neutral" size="sm">
                              {log.actionType}
                            </Badge>
                            <span className="font-bold text-surface-darkCharcoal">{log.summary}</span>
                          </div>
                          <p className="text-[11px] text-surface-muted">
                            Actor: {log.actorEmail} | Target: {log.targetEntity}
                          </p>
                        </div>
                        <span className="text-[11px] font-mono text-surface-muted">
                          {new Date(log.createdAt).toLocaleString('en-IN')}
                        </span>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            )}
          </>
        ) : null}
      </div>
    </div>
  );
};
