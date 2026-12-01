package com.resolvehub.service;

import com.resolvehub.entity.Category;
import com.resolvehub.entity.Complaint;
import com.resolvehub.entity.enums.Priority;

import java.time.OffsetDateTime;

public interface SlaService {
    OffsetDateTime calculateSlaDueAt(Category category, Priority priority, OffsetDateTime baseTime);
    String evaluateSlaStatus(Complaint complaint);
    boolean isOverdue(Complaint complaint);
}
