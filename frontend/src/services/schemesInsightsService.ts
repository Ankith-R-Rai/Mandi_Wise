import { apiClient } from './apiClient';
import type {
  CropRotationResponse,
  FarmContextState,
  FarmerContextSnapshot,
  InsightsOverviewResponse,
  SchemeDetail,
  SchemeFilterOptions,
  SchemeSummary,
} from '../types/schemesInsights';

interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

function buildContextParams(ctx: FarmContextState): Record<string, string | number> {
  const params: Record<string, string | number> = {};
  if (ctx.district.trim()) params.district = ctx.district.trim();
  if (ctx.landAreaAcres.trim() && !Number.isNaN(Number(ctx.landAreaAcres))) {
    const parsed = Number(ctx.landAreaAcres);
    if (parsed > 0) params.landAreaAcres = parsed;
  }
  if (ctx.farmerCategory.trim()) params.farmerCategory = ctx.farmerCategory.trim();
  if (ctx.irrigationType.trim()) params.irrigationType = ctx.irrigationType.trim();
  if (ctx.season.trim()) params.season = ctx.season.trim();
  if (ctx.crop.trim()) params.crop = ctx.crop.trim();
  return params;
}

export const schemesInsightsService = {
  async getFilterOptions(): Promise<SchemeFilterOptions> {
    const response = await apiClient.get<ApiResponse<SchemeFilterOptions>>('/schemes/filters');
    if (response.data?.success && response.data.data) {
      return response.data.data;
    }
    throw new Error('Failed to load scheme and insight filter options');
  },

  async getProfileContext(): Promise<FarmerContextSnapshot> {
    const response = await apiClient.get<ApiResponse<FarmerContextSnapshot>>('/schemes/profile-context');
    if (response.data?.success && response.data.data) {
      return response.data.data;
    }
    return {
      hasFarmProfile: false,
      district: null,
      taluk: null,
      landAreaAcres: null,
      preferredLanguage: null,
    };
  },

  async getSchemes(params: {
    level?: string;
    category?: string;
    status?: string;
    search?: string;
    includeOutdated?: boolean;
    potentiallyEligibleOnly?: boolean;
    context: FarmContextState;
  }): Promise<SchemeSummary[]> {
    const query: Record<string, any> = {
      ...buildContextParams(params.context),
      includeOutdated: params.includeOutdated ?? true,
      potentiallyEligibleOnly: params.potentiallyEligibleOnly ?? false,
    };
    if (params.level) query.level = params.level;
    if (params.category) query.category = params.category;
    if (params.status) query.status = params.status;
    if (params.search?.trim()) query.search = params.search.trim();

    const response = await apiClient.get<ApiResponse<SchemeSummary[]>>('/schemes', { params: query });
    if (response.data?.success && response.data.data) {
      return response.data.data;
    }
    throw new Error('Unable to load government schemes');
  },

  async getSchemeById(id: string, context: FarmContextState): Promise<SchemeDetail> {
    const query = buildContextParams(context);
    const response = await apiClient.get<ApiResponse<SchemeDetail>>(`/schemes/${id}`, { params: query });
    if (response.data?.success && response.data.data) {
      return response.data.data;
    }
    throw new Error('Unable to load scheme details');
  },

  async getInsights(params: {
    commodity?: string;
    category?: string;
    district?: string;
    soilType?: string;
    season?: string;
    reliabilityTier?: string;
    search?: string;
  }): Promise<InsightsOverviewResponse> {
    const query: Record<string, string> = {};
    if (params.commodity?.trim()) query.commodity = params.commodity.trim();
    if (params.category?.trim()) query.category = params.category.trim();
    if (params.district?.trim()) query.district = params.district.trim();
    if (params.soilType?.trim()) query.soilType = params.soilType.trim();
    if (params.season?.trim()) query.season = params.season.trim();
    if (params.reliabilityTier?.trim()) query.reliabilityTier = params.reliabilityTier.trim();
    if (params.search?.trim()) query.search = params.search.trim();

    const response = await apiClient.get<ApiResponse<InsightsOverviewResponse>>('/insights', { params: query });
    if (response.data?.success && response.data.data) {
      return response.data.data;
    }
    throw new Error('Unable to load agricultural insights');
  },

  async getCropRotation(params: {
    previousCrop: string;
    district?: string;
    soilType?: string;
    irrigationType?: string;
    season?: string;
    landAreaAcres?: string;
    sortBy?: 'COMPOSITE' | 'PROFIT' | 'WEATHER_AND_FARM';
  }): Promise<CropRotationResponse> {
    const query: Record<string, string | number> = {
      previousCrop: params.previousCrop || 'Tomato',
      sortBy: params.sortBy || 'COMPOSITE',
    };
    if (params.district?.trim()) query.district = params.district.trim();
    if (params.soilType?.trim()) query.soilType = params.soilType.trim();
    if (params.irrigationType?.trim()) query.irrigationType = params.irrigationType.trim();
    if (params.season?.trim()) query.season = params.season.trim();
    const acresNum = params.landAreaAcres ? Number(params.landAreaAcres) : NaN;
    if (!Number.isNaN(acresNum) && acresNum > 0) {
      query.landAreaAcres = acresNum;
    }

    const response = await apiClient.get<ApiResponse<CropRotationResponse>>('/insights/crop-rotation', {
      params: query,
    });
    if (response.data?.success && response.data.data) {
      return response.data.data;
    }
    throw new Error('Unable to load crop rotation suggestions');
  },
};
