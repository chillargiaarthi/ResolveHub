package com.resolvehub.dto.response;

import com.resolvehub.entity.Complaint;
import com.resolvehub.entity.enums.ComplaintStatus;
import com.resolvehub.entity.enums.Priority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintResponse {
    private UUID id;
    private String ticketNumber;
    private String title;
    private String description;
    private Priority priority;
    private ComplaintStatus status;
    private Long categoryId;
    private String categoryName;
    private UUID customerId;
    private String customerName;
    private String customerEmail;
    private UUID assignedStaffId;
    private String assignedStaffName;
    private OffsetDateTime slaDueAt;
    private OffsetDateTime resolvedAt;
    private OffsetDateTime closedAt;
    private String resolutionNotes;
    private boolean overdue;
    private String slaStatus;
    private FeedbackResponse feedback;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public static ComplaintResponse fromEntity(Complaint complaint, FeedbackResponse feedback) {
        if (complaint == null) return null;
        
        OffsetDateTime now = OffsetDateTime.now();
        boolean isOverdue = complaint.getStatus() != ComplaintStatus.RESOLVED &&
                            complaint.getStatus() != ComplaintStatus.CLOSED &&
                            complaint.getStatus() != ComplaintStatus.REJECTED &&
                            complaint.getSlaDueAt() != null &&
                            now.isAfter(complaint.getSlaDueAt());

        String slaStatus;
        if (complaint.getStatus() == ComplaintStatus.RESOLVED || complaint.getStatus() == ComplaintStatus.CLOSED) {
            if (complaint.getResolvedAt() != null && complaint.getSlaDueAt() != null) {
                slaStatus = complaint.getResolvedAt().isAfter(complaint.getSlaDueAt()) ? "RESOLVED_LATE" : "MET_SLA";
            } else {
                slaStatus = "MET_SLA";
            }
        } else if (isOverdue) {
            slaStatus = "PENDING_OVERDUE";
        } else {
            slaStatus = "PENDING_ON_TRACK";
        }

        return ComplaintResponse.builder()
                .id(complaint.getId())
                .ticketNumber(complaint.getTicketNumber())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .priority(complaint.getPriority())
                .status(complaint.getStatus())
                .categoryId(complaint.getCategory() != null ? complaint.getCategory().getId() : null)
                .categoryName(complaint.getCategory() != null ? complaint.getCategory().getName() : null)
                .customerId(complaint.getCustomer() != null ? complaint.getCustomer().getId() : null)
                .customerName(complaint.getCustomer() != null ? complaint.getCustomer().getFullName() : null)
                .customerEmail(complaint.getCustomer() != null ? complaint.getCustomer().getEmail() : null)
                .assignedStaffId(complaint.getAssignedStaff() != null ? complaint.getAssignedStaff().getId() : null)
                .assignedStaffName(complaint.getAssignedStaff() != null ? complaint.getAssignedStaff().getFullName() : null)
                .slaDueAt(complaint.getSlaDueAt())
                .resolvedAt(complaint.getResolvedAt())
                .closedAt(complaint.getClosedAt())
                .resolutionNotes(complaint.getResolutionNotes())
                .overdue(isOverdue)
                .slaStatus(slaStatus)
                .feedback(feedback)
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .build();
    }
}
