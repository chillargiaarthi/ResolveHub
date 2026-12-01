package com.resolvehub.service;

import com.resolvehub.dto.response.DashboardStatsResponse;
import com.resolvehub.dto.response.StaffPerformanceResponse;
import com.resolvehub.entity.Complaint;
import com.resolvehub.entity.Feedback;
import com.resolvehub.entity.User;
import com.resolvehub.entity.enums.ComplaintStatus;
import com.resolvehub.entity.enums.NotificationType;
import com.resolvehub.entity.enums.Priority;
import com.resolvehub.entity.enums.RoleName;
import com.resolvehub.repository.ComplaintRepository;
import com.resolvehub.repository.FeedbackRepository;
import com.resolvehub.repository.UserRepository;
import com.resolvehub.service.impl.AnalyticsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AnalyticsServiceImpl analyticsService;

    private User staff1;
    private User staff2;
    private Complaint resolvedOnTime;
    private Complaint resolvedLate;
    private Complaint activeOverdue;
    private Complaint activeOnTrack;

    @BeforeEach
    void setUp() {
        staff1 = User.builder()
                .id(UUID.randomUUID())
                .fullName("David Kim")
                .email("tech.support@demo.resolvehub.com")
                .role(RoleName.ROLE_SUPPORT_STAFF)
                .isActive(true)
                .build();

        staff2 = User.builder()
                .id(UUID.randomUUID())
                .fullName("Elena Rostova")
                .email("rewards.support@demo.resolvehub.com")
                .role(RoleName.ROLE_SUPPORT_STAFF)
                .isActive(true)
                .build();

        OffsetDateTime base = OffsetDateTime.now().minusDays(2);

        resolvedOnTime = Complaint.builder()
                .id(UUID.randomUUID())
                .ticketNumber("SBX-2026-000001")
                .status(ComplaintStatus.RESOLVED)
                .priority(Priority.HIGH)
                .createdAt(base)
                .slaDueAt(base.plusHours(12))
                .resolvedAt(base.plusHours(6))
                .assignedStaff(staff1)
                .build();

        resolvedLate = Complaint.builder()
                .id(UUID.randomUUID())
                .ticketNumber("SBX-2026-000002")
                .status(ComplaintStatus.RESOLVED)
                .priority(Priority.HIGH)
                .createdAt(base)
                .slaDueAt(base.plusHours(12))
                .resolvedAt(base.plusHours(18))
                .assignedStaff(staff1)
                .build();

        activeOverdue = Complaint.builder()
                .id(UUID.randomUUID())
                .ticketNumber("SBX-2026-000003")
                .title("POS Outage")
                .status(ComplaintStatus.IN_PROGRESS)
                .priority(Priority.URGENT)
                .createdAt(base)
                .slaDueAt(base.plusHours(4))
                .assignedStaff(staff1)
                .build();

        activeOnTrack = Complaint.builder()
                .id(UUID.randomUUID())
                .ticketNumber("SBX-2026-000004")
                .title("General Inquiry")
                .status(ComplaintStatus.IN_PROGRESS)
                .priority(Priority.LOW)
                .createdAt(OffsetDateTime.now().minusHours(1))
                .slaDueAt(OffsetDateTime.now().plusHours(48))
                .assignedStaff(staff2)
                .build();
    }

    @Test
    void testGetDashboardStats_CalculatesExactMetricsAndPrecision() {
        when(complaintRepository.count()).thenReturn(4L);
        when(complaintRepository.countByStatus(ComplaintStatus.SUBMITTED)).thenReturn(0L);
        when(complaintRepository.countByStatus(ComplaintStatus.ASSIGNED)).thenReturn(0L);
        when(complaintRepository.countByStatus(ComplaintStatus.IN_PROGRESS)).thenReturn(2L);
        when(complaintRepository.countByStatus(ComplaintStatus.RESOLVED)).thenReturn(2L);
        when(complaintRepository.countByStatus(ComplaintStatus.CLOSED)).thenReturn(0L);
        when(complaintRepository.countByStatus(ComplaintStatus.REJECTED)).thenReturn(0L);

        when(complaintRepository.countOverdueComplaints(any())).thenReturn(1L);
        when(complaintRepository.countMetSlaComplaints()).thenReturn(1L);
        when(complaintRepository.countResolvedLateComplaints()).thenReturn(1L);

        when(complaintRepository.findAll()).thenReturn(List.of(resolvedOnTime, resolvedLate, activeOverdue, activeOnTrack));
        when(userRepository.countByRoleAndIsActiveTrue(RoleName.ROLE_CUSTOMER)).thenReturn(5L);
        when(userRepository.countByRoleAndIsActiveTrue(RoleName.ROLE_SUPPORT_STAFF)).thenReturn(2L);

        List<Object[]> categoryCounts = new ArrayList<>();
        categoryCounts.add(new Object[]{"Technical Issue", 4L});
        when(complaintRepository.countComplaintsByCategory()).thenReturn(categoryCounts);

        DashboardStatsResponse stats = analyticsService.getDashboardStats();

        assertNotNull(stats);
        assertEquals(4L, stats.getTotalComplaints());
        assertEquals(2L, stats.getInProgressComplaints());
        assertEquals(2L, stats.getResolvedComplaints());
        assertEquals(1L, stats.getOverdueComplaints());
        assertEquals(1L, stats.getMetSlaComplaints());
        assertEquals(1L, stats.getResolvedLateComplaints());
        // 1 met SLA out of 2 resolved = 50.00%
        assertEquals(50.00, stats.getSlaComplianceRate());
        // avg resolution hours: (6h + 18h) / 2 = 12.00h
        assertEquals(12.00, stats.getAvgResolutionHours());
        assertEquals(5L, stats.getTotalCustomers());
        assertEquals(2L, stats.getTotalStaff());
    }

    @Test
    void testGetStaffPerformance_CalculatesStaffMetricsAndRatings() {
        when(userRepository.findAllByRole(RoleName.ROLE_SUPPORT_STAFF)).thenReturn(List.of(staff1, staff2));
        when(complaintRepository.findAllByAssignedStaffIdOrderByCreatedAtDesc(staff1.getId()))
                .thenReturn(List.of(resolvedOnTime, resolvedLate, activeOverdue));
        when(complaintRepository.findAllByAssignedStaffIdOrderByCreatedAtDesc(staff2.getId()))
                .thenReturn(List.of(activeOnTrack));

        Feedback fb1 = Feedback.builder().id(1L).rating(5).build();
        Feedback fb2 = Feedback.builder().id(2L).rating(4).build();
        when(feedbackRepository.findByComplaintId(resolvedOnTime.getId())).thenReturn(Optional.of(fb1));
        when(feedbackRepository.findByComplaintId(resolvedLate.getId())).thenReturn(Optional.of(fb2));
        when(feedbackRepository.findByComplaintId(activeOverdue.getId())).thenReturn(Optional.empty());
        when(feedbackRepository.findByComplaintId(activeOnTrack.getId())).thenReturn(Optional.empty());

        List<StaffPerformanceResponse> list = analyticsService.getStaffPerformance();

        assertNotNull(list);
        assertEquals(2, list.size());

        // First staff is staff1 because resolved count is 2 (vs staff2 resolved count 0)
        StaffPerformanceResponse p1 = list.get(0);
        assertEquals(staff1.getId(), p1.getStaffId());
        assertEquals(3L, p1.getTotalAssigned());
        assertEquals(2L, p1.getTotalResolved());
        assertEquals(1L, p1.getOnTimeResolutions());
        assertEquals(1L, p1.getLateResolutions());
        assertEquals(1L, p1.getCurrentOverdueTickets());
        assertEquals(12.00, p1.getAvgResolutionHours());
        assertEquals(50.00, p1.getSlaComplianceRate());
        assertEquals(4.50, p1.getAvgRating()); // (5 + 4) / 2 = 4.50

        // Second staff is staff2
        StaffPerformanceResponse p2 = list.get(1);
        assertEquals(staff2.getId(), p2.getStaffId());
        assertEquals(1L, p2.getTotalAssigned());
        assertEquals(0L, p2.getTotalResolved());
        assertEquals(100.00, p2.getSlaComplianceRate()); // Default when totalResolved is 0
    }

    @Test
    void testScanAndTriggerSlaBreachAlerts_DispatchesDeduplicatedAlerts() {
        when(complaintRepository.findActiveOverdueComplaints(any())).thenReturn(List.of(activeOverdue));
        User admin = User.builder().id(UUID.randomUUID()).role(RoleName.ROLE_ADMIN).fullName("Marcus Vance").build();
        when(userRepository.findAllByRole(RoleName.ROLE_ADMIN)).thenReturn(List.of(admin));

        analyticsService.scanAndTriggerSlaBreachAlerts();

        // Alert sent to assigned staff (staff1)
        verify(notificationService, times(1)).sendNotification(
                eq(staff1),
                eq(activeOverdue),
                contains("CRITICAL SLA BREACH"),
                any(),
                eq(NotificationType.SLA_BREACH)
        );

        // Alert sent to admin
        verify(notificationService, times(1)).sendNotification(
                eq(admin),
                eq(activeOverdue),
                contains("SLA BREACH ALERT"),
                any(),
                eq(NotificationType.SLA_BREACH)
        );
    }
}
