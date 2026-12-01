import api from './api';
import { ApiResponse } from '../types/auth';
import { Complaint, ComplaintActivity, CreateComplaintInput, Feedback } from '../types/complaint';

export const complaintService = {
  async createComplaint(data: CreateComplaintInput): Promise<Complaint> {
    const res = await api.post<ApiResponse<Complaint>>('/complaints', data);
    return res.data.data;
  },

  async getMyComplaints(): Promise<Complaint[]> {
    const res = await api.get<ApiResponse<Complaint[]>>('/complaints/my');
    return res.data.data;
  },

  async getComplaintById(id: string): Promise<Complaint> {
    const res = await api.get<ApiResponse<Complaint>>(`/complaints/${id}`);
    return res.data.data;
  },

  async getActivities(complaintId: string): Promise<ComplaintActivity[]> {
    const res = await api.get<ApiResponse<ComplaintActivity[]>>(`/complaints/${complaintId}/activities`);
    return res.data.data;
  },

  async submitFeedback(complaintId: string, feedback: { rating: number; comments?: string }): Promise<Feedback> {
    const res = await api.post<ApiResponse<Feedback>>(`/complaints/${complaintId}/feedback`, feedback);
    return res.data.data;
  },
};
