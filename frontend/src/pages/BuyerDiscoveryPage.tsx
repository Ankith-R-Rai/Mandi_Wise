import React, { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import {
  Store,
  Info,
  RotateCcw,
} from 'lucide-react';
import { RouteCorridorBar } from '../components/buyer/RouteCorridorBar';
import { FastHighwayVisualizer } from '../components/buyer/FastHighwayVisualizer';
import { RouteBuyerCard } from '../components/buyer/RouteBuyerCard';
import { BuyerFiltersToolbar } from '../components/buyer/BuyerFiltersToolbar';
import { DealAuditModal } from '../components/buyer/DealAuditModal';
import { buyerService } from '../services/buyerService';
import type {
  Buyer,
  BuyerFilterOptions,
  RouteBuyerResponse,
} from '../types/buyer';

export const BuyerDiscoveryPage: React.FC = () => {
  const [searchParams] = useSearchParams();

  // Route & filter state (initialized from query params if available)
  const [originDistrict, setOriginDistrict] = useState<string>(
    searchParams.get('origin') || 'Kolar'
  );
  const [destinationDistrict, setDestinationDistrict] = useState<string>(
    searchParams.get('destination') || 'Bengaluru Urban'
  );
  const [selectedCommodity, setSelectedCommodity] = useState<string>(
    searchParams.get('commodity') || 'Tomato'
  );
  const [quantityKg, setQuantityKg] = useState<number>(
    Number(searchParams.get('quantity')) || 1000
  );
  const [selectedBuyerType, setSelectedBuyerType] = useState<string>('');
  const [selectedCorridor, setSelectedCorridor] = useState<string>('');
  const [verifiedOnly, setVerifiedOnly] = useState<boolean>(false);
  const [searchQuery, setSearchQuery] = useState<string>('');
  const [selectedStage, setSelectedStage] = useState<string | null>(null);

  // Data state
  const [filterOptions, setFilterOptions] = useState<BuyerFilterOptions>({
    districts: ['Kolar', 'Bengaluru Rural', 'Bengaluru Urban', 'Tumakuru', 'Mandya', 'Mysuru', 'Belagavi', 'Ballari'],
    buyerTypes: ['COMMERCIAL_KITCHEN', 'HIGHWAY_DHABA', 'BULK_CATERER', 'COMMUNITY_COLLECTIVE', 'AGRO_PROCESSOR'],
    highwayCorridors: ['NH-75', 'NH-48', 'NH-275', 'NH-44', 'NH-50'],
    commodities: ['Tomato', 'Potato', 'Onion', 'Green Chilli', 'Brinjal'],
  });

  const [routeResponse, setRouteResponse] = useState<RouteBuyerResponse | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [auditBuyer, setAuditBuyer] = useState<Buyer | null>(null);

  // Fetch filter options once
  useEffect(() => {
    buyerService.getFilterOptions().then(setFilterOptions);
  }, []);

  // Fetch route buyers whenever route or core parameters change
  useEffect(() => {
    let isCancelled = false;
    setLoading(true);

    buyerService
      .getRouteBuyers(
        originDistrict,
        destinationDistrict,
        selectedCommodity,
        quantityKg
      )
      .then((data) => {
        if (!isCancelled) {
          setRouteResponse(data);
          setLoading(false);
        }
      })
      .catch((err) => {
        if (!isCancelled) {
          console.error('Failed to load route buyers:', err);
          setLoading(false);
        }
      });

    return () => {
      isCancelled = true;
    };
  }, [originDistrict, destinationDistrict, selectedCommodity, quantityKg]);

  // Swap districts
  const handleSwapDistricts = () => {
    const temp = originDistrict;
    setOriginDistrict(destinationDistrict);
    setDestinationDistrict(temp);
  };

  // Filter buyers based on secondary toolbar criteria
  const filterList = (buyers: Buyer[]) => {
    return buyers.filter((b) => {
      if (verifiedOnly && b.verificationStatus !== 'VERIFIED') return false;
      if (selectedBuyerType && b.buyerType !== selectedBuyerType) return false;
      if (selectedCorridor && b.highwayCorridor !== selectedCorridor) return false;
      if (searchQuery.trim()) {
        const q = searchQuery.toLowerCase().trim();
        const matchName = b.name.toLowerCase().includes(q);
        const matchLandmark = b.waypointLandmark?.toLowerCase().includes(q);
        const matchDistrict = b.district.toLowerCase().includes(q);
        if (!matchName && !matchLandmark && !matchDistrict) return false;
      }
      return true;
    });
  };

  const originBuyers = filterList(routeResponse?.originBuyers || []);
  const enRouteBuyers = filterList(routeResponse?.enRouteBuyers || []);
  const destinationBuyers = filterList(routeResponse?.destinationBuyers || []);

  const totalFilteredCount = originBuyers.length + enRouteBuyers.length + destinationBuyers.length;

  const allVisibleBuyers = [
    ...(selectedStage === null || selectedStage === 'ORIGIN' ? originBuyers : []),
    ...(selectedStage === null || selectedStage === 'EN_ROUTE' ? enRouteBuyers : []),
    ...(selectedStage === null || selectedStage === 'DESTINATION' ? destinationBuyers : []),
  ];

  const handleResetFilters = () => {
    setSelectedBuyerType('');
    setSelectedCorridor('');
    setVerifiedOnly(false);
    setSearchQuery('');
    setSelectedStage(null);
  };

  return (
    <div className="w-full min-h-screen bg-[#EDF5F0] pt-28 pb-20 px-4 sm:px-6 lg:px-8">
      <div className="max-w-7xl mx-auto space-y-6">
        {/* Page Hero Header */}
        <div className="bg-white/80 dark:bg-stone-900/80 backdrop-blur-md border border-stone-200 dark:border-stone-800 rounded-3xl p-6 md:p-8 shadow-sm">
          <div className="flex flex-wrap items-center justify-between gap-4">
            <div>
              <div className="inline-flex items-center gap-2 bg-emerald-100 dark:bg-emerald-950/70 text-emerald-800 dark:text-emerald-300 text-xs font-bold px-3 py-1 rounded-full mb-2 border border-emerald-300/50">
                <Store className="w-3.5 h-3.5 text-emerald-600 dark:text-emerald-400" />
                <span>Highway Commercial Transit Discovery</span>
              </div>
              <h1 className="text-2xl sm:text-3xl font-black text-stone-900 dark:text-stone-100 tracking-tight">
                En-Route Buyer Discovery & Deal Audit
              </h1>
              <p className="text-sm text-stone-600 dark:text-stone-400 mt-1 max-w-2xl">
                Discover pre-qualified commercial buyers (highway dhabas, cloud kitchens, bulk caterers, and residential collectives) along your transit highway. Sell directly at higher prices while cutting fuel and APMC cess expenses.
              </p>
            </div>

            {/* Price benchmark pill */}
            <div className="bg-emerald-50 dark:bg-emerald-950/60 border border-emerald-200 dark:border-emerald-800/60 p-4 rounded-2xl text-right">
              <span className="text-[11px] font-bold uppercase tracking-wider text-stone-500 dark:text-stone-400 block">
                APMC Baseline ({selectedCommodity})
              </span>
              <div className="text-xl font-black text-emerald-700 dark:text-emerald-400 font-mono">
                ₹{routeResponse?.mandiModalPricePerKg.toFixed(2) || '22.00'} / kg
              </div>
              <span className="text-[11px] text-emerald-800 dark:text-emerald-300 font-medium">
                Buyer quotes start +₹3 to +₹7 above Mandi
              </span>
            </div>
          </div>
        </div>

        {/* Filters Toolbar */}
        <BuyerFiltersToolbar
          districts={filterOptions.districts}
          commodities={filterOptions.commodities}
          buyerTypes={filterOptions.buyerTypes}
          highwayCorridors={filterOptions.highwayCorridors}
          originDistrict={originDistrict}
          destinationDistrict={destinationDistrict}
          selectedCommodity={selectedCommodity}
          selectedBuyerType={selectedBuyerType}
          selectedCorridor={selectedCorridor}
          verifiedOnly={verifiedOnly}
          searchQuery={searchQuery}
          quantityKg={quantityKg}
          onChangeOrigin={setOriginDistrict}
          onChangeDestination={setDestinationDistrict}
          onSwapDistricts={handleSwapDistricts}
          onChangeCommodity={setSelectedCommodity}
          onChangeBuyerType={setSelectedBuyerType}
          onChangeCorridor={setSelectedCorridor}
          onToggleVerified={() => setVerifiedOnly(!verifiedOnly)}
          onChangeSearch={setSearchQuery}
          onChangeQuantity={setQuantityKg}
          onResetFilters={handleResetFilters}
        />

        {/* Route Corridor Bar Stepper */}
        {routeResponse && (
          <RouteCorridorBar
            originDistrict={originDistrict}
            destinationDistrict={destinationDistrict}
            highwayCorridor={routeResponse.highwayCorridor}
            totalDistanceKm={routeResponse.totalRouteDistanceKm}
            waypoints={routeResponse.corridorWaypoints}
            selectedStage={selectedStage}
            onSelectStage={setSelectedStage}
            buyerCounts={{
              origin: originBuyers.length,
              enRoute: enRouteBuyers.length,
              destination: destinationBuyers.length,
              total: totalFilteredCount,
            }}
          />
        )}

        {/* Ultra-Fast Highway Canvas Route Visualizer */}
        {routeResponse && (
          <FastHighwayVisualizer
            originDistrict={originDistrict}
            destinationDistrict={destinationDistrict}
            highwayCorridor={routeResponse.highwayCorridor}
            totalDistanceKm={routeResponse.totalRouteDistanceKm}
            buyers={allVisibleBuyers}
            onSelectBuyer={(buyer) => setAuditBuyer(buyer)}
          />
        )}

        {/* Buyers Results Grid */}
        <div className="space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <h2 className="text-lg font-bold text-stone-900 dark:text-stone-100 flex items-center gap-2">
              <span>Discovered Commercial Buyers</span>
              <span className="text-xs bg-emerald-100 dark:bg-emerald-900/60 text-emerald-800 dark:text-emerald-300 font-bold px-2.5 py-0.5 rounded-full">
                {allVisibleBuyers.length} Available
              </span>
            </h2>

            <div className="text-xs text-stone-500 dark:text-stone-400">
              Showing buyers quoting for <strong>{selectedCommodity}</strong> along{' '}
              <strong>{originDistrict} → {destinationDistrict}</strong>
            </div>
          </div>

          {loading ? (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
              {[1, 2, 3].map((n) => (
                <div
                  key={n}
                  className="bg-white dark:bg-stone-900 border border-stone-200 dark:border-stone-800 rounded-2xl p-6 h-64 animate-pulse"
                />
              ))}
            </div>
          ) : allVisibleBuyers.length > 0 ? (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
              {allVisibleBuyers.map((buyer) => (
                <RouteBuyerCard
                  key={buyer.id}
                  buyer={buyer}
                  selectedCommodityName={selectedCommodity}
                  mandiBenchmarkPrice={routeResponse?.mandiModalPricePerKg || 22.0}
                  onOpenAudit={(b) => setAuditBuyer(b)}
                />
              ))}
            </div>
          ) : (
            <div className="bg-white dark:bg-stone-900 border border-stone-200 dark:border-stone-800 rounded-2xl p-12 text-center space-y-3">
              <Store className="w-12 h-12 text-stone-400 mx-auto" />
              <h3 className="text-base font-bold text-stone-800 dark:text-stone-200">
                No buyers found for the active filter combination
              </h3>
              <p className="text-xs text-stone-500 dark:text-stone-400 max-w-md mx-auto">
                Try unchecking verified-only, clearing the landmark search, or selecting another transit corridor stage.
              </p>
              <button
                onClick={handleResetFilters}
                className="inline-flex items-center gap-1.5 bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-xs py-2 px-4 rounded-xl transition-colors"
              >
                <RotateCcw className="w-3.5 h-3.5" />
                <span>Reset All Filters</span>
              </button>
            </div>
          )}
        </div>

        {/* Advisory / Disclaimer Banner */}
        <div className="bg-amber-50/70 dark:bg-amber-950/30 border border-amber-200/80 dark:border-amber-800/50 rounded-2xl p-4 flex items-start gap-3 text-xs text-amber-900 dark:text-amber-300">
          <Info className="w-4 h-4 text-amber-600 mt-0.5 shrink-0" />
          <p>
            <strong>Direct Discovery Platform Disclaimer:</strong> MandiWise enables transparent price discovery between farmers and commercial bulk buyers along transit corridors. While listed buyers carry registered APMC or FSSAI trade credentials, weighment and payment settlement should be completed upon physical handover at the designated waypoint.
          </p>
        </div>

        {/* Deal Audit Modal */}
        {auditBuyer && (
          <DealAuditModal
            buyer={auditBuyer}
            commodityName={selectedCommodity}
            quantityKg={quantityKg}
            originDistrict={originDistrict}
            destinationDistrict={destinationDistrict}
            onClose={() => setAuditBuyer(null)}
          />
        )}
      </div>
    </div>
  );
};
