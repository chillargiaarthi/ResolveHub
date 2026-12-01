package com.resolvehub.controller;

import com.resolvehub.dto.response.ApiResponse;
import com.resolvehub.dto.response.DashboardStatsResponse;
import com.resolvehub.dto.response.StaffPerformanceResponse;
import com.resolvehub.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'SUPPORT_STAFF')")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboardStats() {
        return ResponseEntity.ok(ApiResponse.ofSuccess(analyticsService.getDashboardStats()));
    }

    @GetMapping("/staff-performance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<StaffPerformanceResponse>>> getStaffPerformance() {
        return ResponseEntity.ok(ApiResponse.ofSuccess(analyticsService.getStaffPerformance()));
    }

    @PostMapping("/scan-sla")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> triggerSlaScan() {
        analyticsService.scanAndTriggerSlaBreachAlerts();
        return ResponseEntity.ok(ApiResponse.ofSuccess("SLA breach scan completed and alerts dispatched", null));
    }

    @GetMapping("/download-report")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Resource> downloadPowerBiReport() {
        Resource resource = new ClassPathResource("powerbi/ResolveHub_PowerBI_Dashboard.pbix");
        if (!resource.exists()) {
            File localFile = new File("powerbi/ResolveHub_PowerBI_Dashboard.pbix");
            if (!localFile.exists()) {
                localFile = new File("../powerbi/ResolveHub_PowerBI_Dashboard.pbix");
            }
            if (localFile.exists()) {
                resource = new FileSystemResource(localFile);
            }
        }

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ResolveHub_PowerBI_Dashboard.pbix\"")
                .body(resource);
    }
}
