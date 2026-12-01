package com.resolvehub.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffPerformanceResponse {
    private UUID staffId;
    private String staffName;
    private String email;
    private long totalAssigned;
    private long totalResolved;
    private long onTimeResolutions;
    private long lateResolutions;
    private long currentOverdueTickets;
    private double avgResolutionHours;
    private double slaComplianceRate;
    private double avgRating;
}
