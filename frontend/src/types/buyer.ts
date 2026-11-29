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
  quantityKg: number;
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
  quantityKg: number;

  distanceToMandiKm: number;
  distanceToBuyerKm: number;
  fuelSavingsDistanceKm: number;

  mandiModalPricePerKg: number;
  mandiGrossRevenue: number;
  mandiTransportCost: number;
  mandiApmcCessAndCommission: number;
  mandiNetEarnings: number;

  directAgreedPricePerKg: number;
  directGrossRevenue: number;
  directTransportCost: number;
  directCommission: number;
  directNetEarnings: number;

  netFarmerAdvantage: number;
  isDirectDealBetter: boolean;
  grossRevenueDifference: number;
  transportCostSavings: number;
  commissionSavings: number;
  auditSummary: string;
}

export interface BuyerFilterOptions {
  districts: string[];
  buyerTypes: string[];
  highwayCorridors: string[];
  commodities: string[];
}
