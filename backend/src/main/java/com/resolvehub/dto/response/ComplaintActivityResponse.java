package com.resolvehub.dto.response;

import com.resolvehub.entity.ComplaintActivity;
import com.resolvehub.entity.enums.ActivityType;
import com.resolvehub.entity.enums.RoleName;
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
public class ComplaintActivityResponse {
    private Long id;
    private UUID complaintId;
    private UUID actorId;
    private String actorName;
    private RoleName actorRole;
    private ActivityType activityType;
    private String oldValue;
    private String newValue;
    private String comment;
    private OffsetDateTime createdAt;

    public static ComplaintActivityResponse fromEntity(ComplaintActivity activity) {
        if (activity == null) return null;
        return ComplaintActivityResponse.builder()
                .id(activity.getId())
                .complaintId(activity.getComplaint() != null ? activity.getComplaint().getId() : null)
                .actorId(activity.getActor() != null ? activity.getActor().getId() : null)
                .actorName(activity.getActor() != null ? activity.getActor().getFullName() : null)
                .actorRole(activity.getActor() != null ? activity.getActor().getRole() : null)
                .activityType(activity.getActivityType())
                .oldValue(activity.getOldValue())
                .newValue(activity.getNewValue())
                .comment(activity.getComment())
                .createdAt(activity.getCreatedAt())
                .build();
    }
}
