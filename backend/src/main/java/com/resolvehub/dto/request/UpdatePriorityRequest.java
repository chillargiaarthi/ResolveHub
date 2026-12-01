package com.resolvehub.dto.request;

import com.resolvehub.entity.enums.Priority;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePriorityRequest {

    @NotNull(message = "Priority is required")
    private Priority priority;

    private String comment;
}
