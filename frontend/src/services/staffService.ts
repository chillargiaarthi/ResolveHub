import api from './api';
import { ApiResponse } from '../types/auth';
import { Complaint, UpdateStatusInput } from '../types/complaint';

export const staffService = {
  async getAssignedComplaints(): Promise<Complaint[]> {
    const res = await api.get<ApiResponse<Complaint[]>>('/staff/complaints');
    return res.data.data;
  },

  async updateComplaintStatus(complaintId: string, input: UpdateStatusInput): Promise<Complaint> {
    const res = await api.patch<ApiResponse<Complaint>>(`/staff/complaints/${complaintId}/status`, input);
    return res.data.data;
  },
};
