package com.resolvehub.service;

import com.resolvehub.entity.Category;
import com.resolvehub.entity.Complaint;
import com.resolvehub.entity.enums.ComplaintStatus;
import com.resolvehub.entity.enums.Priority;
import com.resolvehub.service.impl.SlaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

class SlaServiceTest {

    private SlaServiceImpl slaService;
    private Category sampleCategory;

    @BeforeEach
    void setUp() {
        slaService = new SlaServiceImpl();
        sampleCategory = Category.builder()
                .id(1L)
                .name("Technical Issue")
                .defaultSlaHours(24)
                .build();
    }

    @Test
    void testCalculateSlaDueAt_UrgentPriority_QuarterMultiplier() {
        OffsetDateTime base = OffsetDateTime.now();
        // 24 hours * 0.25 multiplier = 6 hours (360 minutes)
        OffsetDateTime due = slaService.calculateSlaDueAt(sampleCategory, Priority.URGENT, base);
        assertEquals(base.plusHours(6), due);
    }

    @Test
    void testCalculateSlaDueAt_HighPriority_HalfMultiplier() {
        OffsetDateTime base = OffsetDateTime.now();
        // 24 hours * 0.5 multiplier = 12 hours
        OffsetDateTime due = slaService.calculateSlaDueAt(sampleCategory, Priority.HIGH, base);
        assertEquals(base.plusHours(12), due);
    }

    @Test
    void testCalculateSlaDueAt_MediumPriority_OneMultiplier() {
        OffsetDateTime base = OffsetDateTime.now();
        // 24 hours * 1.0 multiplier = 24 hours
        OffsetDateTime due = slaService.calculateSlaDueAt(sampleCategory, Priority.MEDIUM, base);
        assertEquals(base.plusHours(24), due);
    }

    @Test
    void testEvaluateSlaStatus_ResolvedOnTime() {
        OffsetDateTime now = OffsetDateTime.now();
        Complaint complaint = Complaint.builder()
                .status(ComplaintStatus.RESOLVED)
                .slaDueAt(now.plusHours(5))
                .resolvedAt(now)
                .build();

        String status = slaService.evaluateSlaStatus(complaint);
        assertEquals("MET_SLA", status);
    }

    @Test
    void testEvaluateSlaStatus_ResolvedLate() {
        OffsetDateTime now = OffsetDateTime.now();
        Complaint complaint = Complaint.builder()
                .status(ComplaintStatus.RESOLVED)
                .slaDueAt(now.minusHours(2))
                .resolvedAt(now)
                .build();

        String status = slaService.evaluateSlaStatus(complaint);
        assertEquals("RESOLVED_LATE", status);
    }

    @Test
    void testEvaluateSlaStatus_PendingOverdue() {
        OffsetDateTime now = OffsetDateTime.now();
        Complaint complaint = Complaint.builder()
                .status(ComplaintStatus.IN_PROGRESS)
                .slaDueAt(now.minusHours(1))
                .build();

        String status = slaService.evaluateSlaStatus(complaint);
        assertEquals("PENDING_OVERDUE", status);
        assertTrue(slaService.isOverdue(complaint));
    }

    @Test
    void testEvaluateSlaStatus_PendingOnTrack() {
        OffsetDateTime now = OffsetDateTime.now();
        Complaint complaint = Complaint.builder()
                .status(ComplaintStatus.IN_PROGRESS)
                .slaDueAt(now.plusHours(5))
                .build();

        String status = slaService.evaluateSlaStatus(complaint);
        assertEquals("PENDING_ON_TRACK", status);
        assertFalse(slaService.isOverdue(complaint));
    }
}
