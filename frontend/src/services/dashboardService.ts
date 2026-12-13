import { apiClient } from './apiClient';
import type { FarmerDashboardData } from '../types/dashboard';

interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data: T;
}

export const dashboardService = {
  async getDashboard(): Promise<FarmerDashboardData> {
    const response = await apiClient.get<ApiResponse<FarmerDashboardData>>('/dashboard');
    if (response.data?.success && response.data.data) {
      return response.data.data;
    }
    throw new Error('Unable to load farmer dashboard');
  },
};
