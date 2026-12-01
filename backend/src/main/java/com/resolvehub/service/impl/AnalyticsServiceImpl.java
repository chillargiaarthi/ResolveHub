package com.resolvehub.service.impl;

import com.resolvehub.dto.response.CategoryTrendResponse;
import com.resolvehub.dto.response.DashboardStatsResponse;
import com.resolvehub.dto.response.StaffPerformanceResponse;
import com.resolvehub.entity.Complaint;
import com.resolvehub.entity.Feedback;
import com.resolvehub.entity.User;
import com.resolvehub.entity.enums.ComplaintStatus;
import com.resolvehub.entity.enums.NotificationType;
import com.resolvehub.entity.enums.RoleName;
import com.resolvehub.repository.ComplaintRepository;
import com.resolvehub.repository.FeedbackRepository;
import com.resolvehub.repository.UserRepository;
import com.resolvehub.service.AnalyticsService;
import com.resolvehub.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsServiceImpl implements AnalyticsService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final FeedbackRepository feedbackRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats() {
        OffsetDateTime now = OffsetDateTime.now();

        long total = complaintRepository.count();
        long submitted = complaintRepository.countByStatus(ComplaintStatus.SUBMITTED);
        long assigned = complaintRepository.countByStatus(ComplaintStatus.ASSIGNED);
        long inProgress = complaintRepository.countByStatus(ComplaintStatus.IN_PROGRESS);
        long resolved = complaintRepository.countByStatus(ComplaintStatus.RESOLVED);
        long closed = complaintRepository.countByStatus(ComplaintStatus.CLOSED);
        long rejected = complaintRepository.countByStatus(ComplaintStatus.REJECTED);

        long overdue = complaintRepository.countOverdueComplaints(now);
        long metSla = complaintRepository.countMetSlaComplaints();
        long resolvedLate = complaintRepository.countResolvedLateComplaints();

        long totalResolved = metSla + resolvedLate;
        double slaComplianceRate = totalResolved > 0
                ? Math.round(((double) metSla / totalResolved) * 10000.0) / 100.0
                : 100.0;

        // Calculate average resolution hours with sub-second accuracy matching PostgreSQL EXTRACT(EPOCH)
        List<Complaint> allResolved = complaintRepository.findAll().stream()
                .filter(c -> (c.getStatus() == ComplaintStatus.RESOLVED || c.getStatus() == ComplaintStatus.CLOSED) && c.getResolvedAt() != null)
                .toList();

        double avgResolutionHours = 0.0;
        if (!allResolved.isEmpty()) {
            double totalHours = allResolved.stream()
                    .mapToDouble(c -> Math.max(0.0, Duration.between(c.getCreatedAt(), c.getResolvedAt()).toMillis() / 3600000.0))
                    .sum();
            avgResolutionHours = Math.round((totalHours / allResolved.size()) * 100.0) / 100.0;
        }

        long totalCustomers = userRepository.countByRoleAndIsActiveTrue(RoleName.ROLE_CUSTOMER);
        long totalStaff = userRepository.countByRoleAndIsActiveTrue(RoleName.ROLE_SUPPORT_STAFF);

        // Status Breakdown Map
        Map<String, Long> statusBreakdown = new HashMap<>();
        statusBreakdown.put("SUBMITTED", submitted);
        statusBreakdown.put("ASSIGNED", assigned);
        statusBreakdown.put("IN_PROGRESS", inProgress);
        statusBreakdown.put("RESOLVED", resolved);
        statusBreakdown.put("CLOSED", closed);
        statusBreakdown.put("REJECTED", rejected);

        // Category Breakdown Map
        Map<String, Long> categoryBreakdown = new HashMap<>();
        complaintRepository.countComplaintsByCategory().forEach(row -> {
            String catName = (String) row[0];
            Long count = (Long) row[1];
            categoryBreakdown.put(catName, count);
        });

        // Category trend response
        List<CategoryTrendResponse> monthlyTrends = categoryBreakdown.entrySet().stream()
                .map(e -> CategoryTrendResponse.builder().categoryName(e.getKey()).count(e.getValue()).build())
                .sorted(Comparator.comparingLong(CategoryTrendResponse::getCount).reversed())
                .toList();

        return DashboardStatsResponse.builder()
                .totalComplaints(total)
                .pendingComplaints(submitted + assigned)
                .inProgressComplaints(inProgress)
                .resolvedComplaints(resolved)
                .closedComplaints(closed)
                .rejectedComplaints(rejected)
                .overdueComplaints(overdue)
                .metSlaComplaints(metSla)
                .resolvedLateComplaints(resolvedLate)
                .slaComplianceRate(slaComplianceRate)
                .avgResolutionHours(avgResolutionHours)
                .totalCustomers(totalCustomers)
                .totalStaff(totalStaff)
                .statusBreakdown(statusBreakdown)
                .categoryBreakdown(categoryBreakdown)
                .monthlyTrends(monthlyTrends)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffPerformanceResponse> getStaffPerformance() {
        List<User> staffMembers = userRepository.findAllByRole(RoleName.ROLE_SUPPORT_STAFF);
        List<StaffPerformanceResponse> performanceList = new ArrayList<>();
        OffsetDateTime now = OffsetDateTime.now();

        for (User staff : staffMembers) {
            List<Complaint> assignedComplaints = complaintRepository.findAllByAssignedStaffIdOrderByCreatedAtDesc(staff.getId());

            long totalAssigned = assignedComplaints.size();
            List<Complaint> resolvedTickets = assignedComplaints.stream()
                    .filter(c -> c.getStatus() == ComplaintStatus.RESOLVED || c.getStatus() == ComplaintStatus.CLOSED)
                    .toList();
            long totalResolved = resolvedTickets.size();

            long onTime = resolvedTickets.stream()
                    .filter(c -> c.getResolvedAt() != null && c.getSlaDueAt() != null && !c.getResolvedAt().isAfter(c.getSlaDueAt()))
                    .count();
            long late = totalResolved - onTime;

            long currentOverdue = assignedComplaints.stream()
                    .filter(c -> c.getStatus() != ComplaintStatus.RESOLVED &&
                                 c.getStatus() != ComplaintStatus.CLOSED &&
                                 c.getStatus() != ComplaintStatus.REJECTED &&
                                 c.getSlaDueAt() != null &&
                                 now.isAfter(c.getSlaDueAt()))
                    .count();

            double avgHours = 0.0;
            if (!resolvedTickets.isEmpty()) {
                double hoursSum = resolvedTickets.stream()
                        .filter(c -> c.getResolvedAt() != null)
                        .mapToDouble(c -> Math.max(0.0, Duration.between(c.getCreatedAt(), c.getResolvedAt()).toMillis() / 3600000.0))
                        .sum();
                avgHours = Math.round((hoursSum / resolvedTickets.size()) * 100.0) / 100.0;
            }

            double slaCompliance = totalResolved > 0
                    ? Math.round(((double) onTime / totalResolved) * 10000.0) / 100.0
                    : 100.0;

            // Calculate average rating from feedback with 2 decimal precision
            double avgRating = 0.0;
            List<Integer> ratings = assignedComplaints.stream()
                    .map(c -> feedbackRepository.findByComplaintId(c.getId()).map(Feedback::getRating).orElse(null))
                    .filter(Objects::nonNull)
                    .toList();
            if (!ratings.isEmpty()) {
                avgRating = Math.round((ratings.stream().mapToInt(Integer::intValue).average().orElse(0.0)) * 100.0) / 100.0;
            }

            performanceList.add(StaffPerformanceResponse.builder()
                    .staffId(staff.getId())
                    .staffName(staff.getFullName())
                    .email(staff.getEmail())
                    .totalAssigned(totalAssigned)
                    .totalResolved(totalResolved)
                    .onTimeResolutions(onTime)
                    .lateResolutions(late)
                    .currentOverdueTickets(currentOverdue)
                    .avgResolutionHours(avgHours)
                    .slaComplianceRate(slaCompliance)
                    .avgRating(avgRating)
                    .build());
        }

        // Sort by total resolved descending
        performanceList.sort(Comparator.comparingLong(StaffPerformanceResponse::getTotalResolved).reversed());
        return performanceList;
    }

    @Override
    @Transactional
    public void scanAndTriggerSlaBreachAlerts() {
        OffsetDateTime now = OffsetDateTime.now();
        List<Complaint> overdueList = complaintRepository.findActiveOverdueComplaints(now);

        for (Complaint complaint : overdueList) {
            // Deduplicated alert for assigned staff
            if (complaint.getAssignedStaff() != null) {
                notificationService.sendNotification(
                        complaint.getAssignedStaff(),
                        complaint,
                        "CRITICAL SLA BREACH: " + complaint.getTicketNumber(),
                        "Ticket '" + complaint.getTitle() + "' has exceeded its resolution deadline (" + complaint.getSlaDueAt() + ") and is now OVERDUE.",
                        NotificationType.SLA_BREACH
                );
            }

            // Deduplicated alert for Admin users
            List<User> admins = userRepository.findAllByRole(RoleName.ROLE_ADMIN);
            for (User admin : admins) {
                notificationService.sendNotification(
                        admin,
                        complaint,
                        "SLA BREACH ALERT: " + complaint.getTicketNumber(),
                        "Ticket '" + complaint.getTitle() + "' assigned to " +
                                (complaint.getAssignedStaff() != null ? complaint.getAssignedStaff().getFullName() : "Unassigned") +
                                " has breached its SLA deadline.",
                        NotificationType.SLA_BREACH
                );
            }
        }
    }
}
