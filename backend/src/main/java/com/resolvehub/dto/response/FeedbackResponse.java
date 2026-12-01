package com.resolvehub.dto.response;

import com.resolvehub.entity.Feedback;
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
public class FeedbackResponse {
    private Long id;
    private UUID complaintId;
    private UUID customerId;
    private String customerName;
    private Integer rating;
    private String comments;
    private OffsetDateTime createdAt;

    public static FeedbackResponse fromEntity(Feedback feedback) {
        if (feedback == null) return null;
        return FeedbackResponse.builder()
                .id(feedback.getId())
                .complaintId(feedback.getComplaint() != null ? feedback.getComplaint().getId() : null)
                .customerId(feedback.getCustomer() != null ? feedback.getCustomer().getId() : null)
                .customerName(feedback.getCustomer() != null ? feedback.getCustomer().getFullName() : null)
                .rating(feedback.getRating())
                .comments(feedback.getComments())
                .createdAt(feedback.getCreatedAt())
                .build();
    }
}
