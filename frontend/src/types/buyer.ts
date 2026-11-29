export type BuyerType =
  | 'COMMERCIAL_KITCHEN'
  | 'HIGHWAY_DHABA'
  | 'BULK_CATERER'
  | 'COMMUNITY_COLLECTIVE'
  | 'AGRO_PROCESSOR'
  | 'RESTAURANT_CHAIN'
  | 'RETAIL_SUPERMARKET';

export type VerificationStatus = 'VERIFIED' | 'UNVERIFIED' | 'PENDING';

export type CorridorStage = 'ORIGIN' | 'EN_ROUTE' | 'DESTINATION';

export interface BuyerCommodity {
  commodityName: string;
  normalizedName: string;
  buyingCapacityKg: number;
  quotedPricePerKg: number;
  mandiPriceBenchmarkPerKg: number;
  retailMarketPricePerKg?: number;
  premiumOverMandiPerKg?: number;
  minGradeAccepted?: string;
}

export interface Buyer {
  id: string;
  name: string;
  buyerType: BuyerType;
  contactPerson: string;
  phoneNumber: string;
  email?: string;
  address: string;
  district: string;
  state: string;
  highwayCorridor?: string;
  waypointLandmark?: string;
  latitude?: number;
  longitude?: number;
  verificationStatus: VerificationStatus;
  verificationBadgeReason?: string;
  operatingHours?: string;
  commodities: BuyerCommodity[];
  stage?: CorridorStage;
  distanceFromOriginKm?: number;
}

export interface RouteBuyerResponse {
  originDistrict: string;
  destinationDistrict: string;
  highwayCorridor: string;
  totalRouteDistanceKm: number;
  corridorWaypoints: string[];
  originBuyers: Buyer[];
  enRouteBuyers: Buyer[];
  destinationBuyers: Buyer[];
  totalBuyersFound: number;
  mandiModalPricePerKg: number;
  estimatedMandiNetEarnings: number;
}

export interface DealAuditRequest {
  buyerId: string;
  commodityName?: string;
  quantityKg: number; // Total lot
  buyerVolumeKg?: number; // Volume sold to buyer
  originDistrict?: string;
  destinationDistrict?: string;
  negotiatedPricePerKg?: number | null;
  transportRatePerKm?: number;
}

export interface DealAuditResponse {
  buyerName: string;
  buyerType: string;
  verificationStatus: string;
  commodityName: string;

  // Split-Lot Volumes
  totalLotKg: number;
  buyerVolumeKg: number;
  mandiVolumeKg: number;
  buyerCapacityKg: number;

  distanceToMandiKm: number;
  distanceToBuyerKm: number;

  // Baseline: 100% Mandi Auction Path
  mandiModalPricePerKg: number;
  mandiGrossRevenue: number;
  mandiTransportCost: number;
  mandiApmcCessAndCommission: number;
  mandiNetEarnings: number;

  // Hybrid Strategy: En-Route Sale + Mandi Remainder
  directAgreedPricePerKg: number;
  buyerPortionGrossRevenue: number;
  mandiPortionGrossRevenue: number;
  hybridTotalGrossRevenue: number;
  hybridTransportCost: number;
  hybridMandiCess: number;
  hybridNetEarnings: number;

  // Net Advantage
  netFarmerAdvantage: number;
  isDirectDealBetter: boolean;
  grossRevenueBoost: number;
  commissionSavings: number;
  auditSummary: string;

  // Backward-compatible aliases
  quantityKg?: number;
  directGrossRevenue?: number;
  directTransportCost?: number;
  directCommission?: number;
  directNetEarnings?: number;
  grossRevenueDifference?: number;
  transportCostSavings?: number;
  fuelSavingsDistanceKm?: number;
}

export interface BuyerFilterOptions {
  districts: string[];
  buyerTypes: string[];
  highwayCorridors: string[];
  commodities: string[];
}
