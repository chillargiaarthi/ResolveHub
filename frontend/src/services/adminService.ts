import api from './api';
import { ApiResponse } from '../types/auth';
import { Complaint, Priority } from '../types/complaint';
import { CreateStaffInput, UserProfile } from '../types/user';

export interface PaginatedResult<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export const adminService = {
  async getAllComplaints(params?: {
    status?: string;
    priority?: string;
    categoryId?: number;
    staffId?: string;
    search?: string;
    page?: number;
    size?: number;
  }): Promise<PaginatedResult<Complaint>> {
    const res = await api.get<ApiResponse<PaginatedResult<Complaint>>>('/admin/complaints', { params });
    return res.data.data;
  },

  async assignComplaint(complaintId: string, staffId: string, comment?: string): Promise<Complaint> {
    const res = await api.patch<ApiResponse<Complaint>>(`/admin/complaints/${complaintId}/assign`, {
      staffId,
      comment,
    });
    return res.data.data;
  },

  async updatePriority(complaintId: string, priority: Priority, comment?: string): Promise<Complaint> {
    const res = await api.patch<ApiResponse<Complaint>>(`/admin/complaints/${complaintId}/priority`, {
      priority,
      comment,
    });
    return res.data.data;
  },

  async getAllStaff(): Promise<UserProfile[]> {
    const res = await api.get<ApiResponse<UserProfile[]>>('/admin/staff');
    return res.data.data;
  },

  async getActiveStaff(): Promise<UserProfile[]> {
    const res = await api.get<ApiResponse<UserProfile[]>>('/admin/staff/active');
    return res.data.data;
  },

  async createStaff(data: CreateStaffInput): Promise<UserProfile> {
    const res = await api.post<ApiResponse<UserProfile>>('/admin/staff', data);
    return res.data.data;
  },

  async toggleStaffStatus(staffId: string): Promise<UserProfile> {
    const res = await api.patch<ApiResponse<UserProfile>>(`/admin/staff/${staffId}/toggle`);
    return res.data.data;
  },
};
