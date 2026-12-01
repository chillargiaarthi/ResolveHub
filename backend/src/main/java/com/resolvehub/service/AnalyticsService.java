package com.resolvehub.service;

import com.resolvehub.dto.response.DashboardStatsResponse;
import com.resolvehub.dto.response.StaffPerformanceResponse;

import java.util.List;

public interface AnalyticsService {
    DashboardStatsResponse getDashboardStats();
    List<StaffPerformanceResponse> getStaffPerformance();
    void scanAndTriggerSlaBreachAlerts();
}
