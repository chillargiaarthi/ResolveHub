package com.resolvehub.controller;

import com.resolvehub.dto.request.UpdateStatusRequest;
import com.resolvehub.dto.response.ApiResponse;
import com.resolvehub.dto.response.ComplaintResponse;
import com.resolvehub.security.UserPrincipal;
import com.resolvehub.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/staff")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPPORT_STAFF', 'ADMIN')")
public class StaffController {

    private final ComplaintService complaintService;

    @GetMapping("/complaints")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getAssignedComplaints(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<ComplaintResponse> complaints = complaintService.getStaffComplaints(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ofSuccess(complaints));
    }

    @PatchMapping("/complaints/{id}/status")
    public ResponseEntity<ApiResponse<ComplaintResponse>> updateComplaintStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateStatusRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ComplaintResponse response = complaintService.updateStatus(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.ofSuccess("Complaint status updated to " + response.getStatus(), response));
    }
}
