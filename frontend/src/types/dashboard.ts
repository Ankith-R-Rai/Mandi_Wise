import type { Farm, FarmerProfile } from './auth';
import type { CropRotationSuggestion, DistrictWeatherSnapshot } from './schemesInsights';

export interface RecommendationLogItem {
  id: string;
  commodityName: string;
  quantityKg: number;
  originDistrict: string;
  recommendedMarketName: string;
  recommendedMarketDistrict: string | null;
  modalPricePerQuintal: number;
  estimatedNetEarnings: number;
  transportCost: number;
  vehicleType: string | null;
  grade: string | null;
  createdAt: string;
}

export interface QualityAssessmentLogItem {
  id: string;
  vegetableType: string;
  estimatedGrade: string;
  colorClassification: string | null;
  confidenceScore: number | null;
  defectSummary: string | null;
  imageFilename: string | null;
  createdAt: string;
}

export interface DistrictPriceHighlight {
  commodityName: string;
  marketName: string;
  district: string;
  modalPrice: number;
  observationDate: string;
  freshnessStatus: 'FRESH' | 'ACCEPTABLE' | 'STALE' | string;
  sourceLabel: string;
  districtMatched: boolean;
}

export interface FarmerDashboardData {
  profile: FarmerProfile;
  farms: Farm[];
  activeDistrict: string | null;
  totalLandAreaAcres: number;
  recentRecommendations: RecommendationLogItem[];
  recentQualityChecks: QualityAssessmentLogItem[];
  districtWeather: DistrictWeatherSnapshot | null;
  districtMarketHighlights: DistrictPriceHighlight[];
  eligibleSchemesCount: number;
  totalSchemesCount: number;
  topNextCrop: CropRotationSuggestion | null;
  dataAttributionNote: string;
}
