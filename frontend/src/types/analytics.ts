export interface DashboardStats {
  totalComplaints: number;
  pendingComplaints: number;
  inProgressComplaints: number;
  resolvedComplaints: number;
  closedComplaints: number;
  rejectedComplaints: number;
  overdueComplaints: number;
  metSlaComplaints: number;
  resolvedLateComplaints: number;
  slaComplianceRate: number;
  avgResolutionHours: number;
  totalCustomers: number;
  totalStaff: number;
  statusBreakdown: Record<string, number>;
  categoryBreakdown: Record<string, number>;
  monthlyTrends: Array<{ categoryName: string; count: number }>;
}

export interface StaffPerformance {
  staffId: string;
  staffName: string;
  email: string;
  totalAssigned: number;
  totalResolved: number;
  onTimeResolutions: number;
  lateResolutions: number;
  currentOverdueTickets: number;
  avgResolutionHours: number;
  slaComplianceRate: number;
  avgRating: number;
}
