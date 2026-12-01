import api from './api';
import { ApiResponse } from '../types/auth';
import { DashboardStats, StaffPerformance } from '../types/analytics';

export const analyticsService = {
  async getDashboardStats(): Promise<DashboardStats> {
    const res = await api.get<ApiResponse<DashboardStats>>('/analytics/dashboard');
    return res.data.data;
  },

  async getStaffPerformance(): Promise<StaffPerformance[]> {
    const res = await api.get<ApiResponse<StaffPerformance[]>>('/analytics/staff-performance');
    return res.data.data;
  },

  async triggerSlaScan(): Promise<void> {
    await api.post('/analytics/scan-sla');
  },

  async downloadReport(): Promise<Blob> {
    const res = await api.get('/analytics/download-report', {
      responseType: 'blob',
    });
    return res.data;
  },
};
