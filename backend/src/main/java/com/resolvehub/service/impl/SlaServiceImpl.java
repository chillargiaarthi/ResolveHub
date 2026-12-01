package com.resolvehub.service.impl;

import com.resolvehub.entity.Category;
import com.resolvehub.entity.Complaint;
import com.resolvehub.entity.enums.ComplaintStatus;
import com.resolvehub.entity.enums.Priority;
import com.resolvehub.service.SlaService;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class SlaServiceImpl implements SlaService {

    @Override
    public OffsetDateTime calculateSlaDueAt(Category category, Priority priority, OffsetDateTime baseTime) {
        if (baseTime == null) {
            baseTime = OffsetDateTime.now();
        }

        int baseHours = (category != null && category.getDefaultSlaHours() != null)
                ? category.getDefaultSlaHours()
                : 48;

        double multiplier = (priority != null) ? priority.getSlaMultiplier() : 1.0;
        long totalMinutes = Math.round(baseHours * multiplier * 60);

        return baseTime.plusMinutes(totalMinutes);
    }

    @Override
    public String evaluateSlaStatus(Complaint complaint) {
        if (complaint == null) return "UNKNOWN";

        ComplaintStatus status = complaint.getStatus();
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime slaDueAt = complaint.getSlaDueAt();
        OffsetDateTime resolvedAt = complaint.getResolvedAt();

        if (status == ComplaintStatus.RESOLVED || status == ComplaintStatus.CLOSED) {
            if (resolvedAt != null && slaDueAt != null) {
                return resolvedAt.isAfter(slaDueAt) ? "RESOLVED_LATE" : "MET_SLA";
            }
            return "MET_SLA";
        }

        if (status == ComplaintStatus.REJECTED) {
            return "REJECTED";
        }

        if (slaDueAt != null && now.isAfter(slaDueAt)) {
            return "PENDING_OVERDUE";
        }

        return "PENDING_ON_TRACK";
    }

    @Override
    public boolean isOverdue(Complaint complaint) {
        if (complaint == null) return false;
        ComplaintStatus status = complaint.getStatus();
        if (status == ComplaintStatus.RESOLVED || status == ComplaintStatus.CLOSED || status == ComplaintStatus.REJECTED) {
            return false;
        }
        return complaint.getSlaDueAt() != null && OffsetDateTime.now().isAfter(complaint.getSlaDueAt());
    }
}
