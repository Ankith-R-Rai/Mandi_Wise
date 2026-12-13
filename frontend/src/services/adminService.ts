import { apiClient } from './apiClient';
import type {
  AdminCommodity,
  AdminCommodityRequest,
  AdminMarket,
  AdminMarketRequest,
  AdminOverview,
} from '../types/admin';

interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data: T;
}

export const adminService = {
  async getOverview(): Promise<AdminOverview> {
    const res = await apiClient.get<ApiResponse<AdminOverview>>('/admin/overview');
    return res.data.data;
  },

  async triggerCanonicalSync(): Promise<{ recordsProcessed: number }> {
    const res = await apiClient.post<ApiResponse<{ recordsProcessed: number }>>(
      '/admin/ingestion/sync',
      undefined,
      { timeout: 120000 }
    );
    return res.data.data;
  },

  async getMarkets(): Promise<AdminMarket[]> {
    const res = await apiClient.get<ApiResponse<AdminMarket[]>>('/admin/markets');
    return res.data.data;
  },

  async createMarket(req: AdminMarketRequest): Promise<AdminMarket> {
    const res = await apiClient.post<ApiResponse<AdminMarket>>('/admin/markets', req);
    return res.data.data;
  },

  async toggleMarketStatus(id: string): Promise<AdminMarket> {
    const res = await apiClient.patch<ApiResponse<AdminMarket>>(`/admin/markets/${id}/status`);
    return res.data.data;
  },

  async getCommodities(): Promise<AdminCommodity[]> {
    const res = await apiClient.get<ApiResponse<AdminCommodity[]>>('/admin/commodities');
    return res.data.data;
  },

  async createCommodity(req: AdminCommodityRequest): Promise<AdminCommodity> {
    const res = await apiClient.post<ApiResponse<AdminCommodity>>('/admin/commodities', req);
    return res.data.data;
  },

  async toggleCommodityStatus(id: string): Promise<AdminCommodity> {
    const res = await apiClient.patch<ApiResponse<AdminCommodity>>(`/admin/commodities/${id}/status`);
    return res.data.data;
  },
};
