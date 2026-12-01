package com.resolvehub.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {
    private long totalComplaints;
    private long pendingComplaints;
    private long inProgressComplaints;
    private long resolvedComplaints;
    private long closedComplaints;
    private long rejectedComplaints;
    private long overdueComplaints;
    private long metSlaComplaints;
    private long resolvedLateComplaints;
    private double slaComplianceRate;
    private double avgResolutionHours;
    private long totalCustomers;
    private long totalStaff;
    private Map<String, Long> statusBreakdown;
    private Map<String, Long> categoryBreakdown;
    private List<CategoryTrendResponse> monthlyTrends;
}
