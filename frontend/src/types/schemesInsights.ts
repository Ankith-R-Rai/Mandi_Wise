export type EligibilityMatchStatus =
  | 'POTENTIALLY_ELIGIBLE'
  | 'PARTIAL_MATCH_CHECK_CRITERIA'
  | 'NOT_MATCHING_CRITERIA'
  | 'INSUFFICIENT_CONTEXT';

export interface FarmContextState {
  district: string;
  landAreaAcres: string;
  farmerCategory: string;
  irrigationType: string;
  soilType: string;
  season: string;
  crop: string;
}

export interface FarmerContextSnapshot {
  hasFarmProfile: boolean;
  district: string | null;
  taluk: string | null;
  landAreaAcres: number | null;
  preferredLanguage: string | null;
}

export interface SchemeSummary {
  id: string;
  slug: string;
  name: string;
  shortSummary: string;
  category: string;
  administeringDepartment: string;
  level: string;
  state: string | null;
  benefitsSummary: string;
  eligibilitySummary: string;
  officialSourceLabel: string;
  applicationUrl: string | null;
  lastVerifiedAt: string;
  deadlineText: string | null;
  schemeStatus: string;
  outdated: boolean;
  verificationNotice: string | null;
  eligibilityMatch: EligibilityMatchStatus;
  matchReasons: string[];
  missingContextFields: string[];
  unmetCriteria: string[];
  additionalConditionsToVerify: string[];
  advisoryDisclaimer: string;
}

export interface SchemeDetail extends SchemeSummary {
  description: string;
  requiredDocuments: string[];
  applicationSteps: string[];
  maxLandAreaAcres: number | null;
  minLandAreaAcres: number | null;
  eligibleFarmerCategories: string;
  eligibleIrrigationTypes: string;
  applicableSeasons: string;
  targetDistricts: string;
  targetCrops: string;
}

export interface SchemeFilterOptions {
  levels: string[];
  categories: string[];
  statuses: string[];
  districts: string[];
  crops: string[];
  soilTypes: string[];
  irrigationTypes: string[];
  farmerCategories: string[];
  seasons: string[];
}

export interface AgriculturalInsight {
  id: string;
  slug: string;
  title: string;
  category: string;
  summary: string;
  content: string;
  district: string | null;
  districtSpecific: boolean;
  personalizedMatch: boolean;
  reliabilityTier: 'OFFICIAL_EXTENSION' | 'EDUCATIONAL_GENERAL' | 'UNVERIFIED';
  publicationStatus: string;
  sourceLabel: string;
  sourceUrl: string | null;
  lastVerifiedAt: string;
  outdated: boolean;
  commodities: string[];
  applicableSoilTypes: string;
  applicableSeasons: string;
}

export interface InsightsOverviewResponse {
  insights: AgriculturalInsight[];
  activeContextUsed: Record<string, string>;
  missingContextNotices: string[];
  advisoryDisclaimer: string;
}

export type RotationSortBy = 'COMPOSITE' | 'PROFIT' | 'WEATHER_AND_FARM';

export interface DistrictWeatherSnapshot {
  district: string;
  avgTempMinC: number;
  avgTempMaxC: number;
  totalRain14dMm: number;
  rainyDaysCount: number;
  outlookWindowLabel: string;
  liveForecast: boolean;
  sourceLabel: string;
  sourceUrl: string | null;
  retrievedAt: string;
}

export interface CropRotationSuggestion {
  slug: string;
  recommendedNextCrop: string;
  recommendedFamily: string;
  suitabilityScore: number;
  compositeScore: number;
  agronomyScore: number;
  weatherScore: number;
  profitScore: number;
  weatherFitSummary: string;
  priceBasisType: 'AGMARKNET_LIVE' | 'GOVT_MSP' | 'MARKET_LINKED_ESTIMATE' | string;
  priceBasisLabel: string;
  estimatedPricePerQuintal: number;
  expectedYieldMinQAcre: number;
  expectedYieldMaxQAcre: number;
  estimatedCostPerAcre: number;
  estimatedNetMinPerAcre: number;
  estimatedNetMaxPerAcre: number;
  estimatedTotalNetMinForFarm: number | null;
  estimatedTotalNetMaxForFarm: number | null;
  economicSourceLabel: string;
  matchedConditions: string[];
  agronomicRationale: string;
  soilBenefitSummary: string;
  cautionsAndLimitations: string;
  sourceLabel: string;
  lastVerifiedAt: string;
}

export interface CropRotationResponse {
  previousCrop: string;
  previousCropFamily: string;
  sortBy: RotationSortBy;
  landAreaAcres: number | null;
  weatherSnapshot: DistrictWeatherSnapshot | null;
  suggestions: CropRotationSuggestion[];
  missingContextWarnings: string[];
  advisoryDisclaimer: string;
}
