package com.resolvehub.controller;

import com.resolvehub.dto.request.CreateComplaintRequest;
import com.resolvehub.dto.request.SubmitFeedbackRequest;
import com.resolvehub.dto.response.ApiResponse;
import com.resolvehub.dto.response.ComplaintActivityResponse;
import com.resolvehub.dto.response.ComplaintResponse;
import com.resolvehub.dto.response.FeedbackResponse;
import com.resolvehub.security.UserPrincipal;
import com.resolvehub.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<ComplaintResponse>> createComplaint(
            @Valid @RequestBody CreateComplaintRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ComplaintResponse response = complaintService.createComplaint(request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ofSuccess("Complaint submitted successfully", response));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<ComplaintResponse>>> getMyComplaints(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<ComplaintResponse> response = complaintService.getCustomerComplaints(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ofSuccess(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ComplaintResponse>> getComplaintById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        ComplaintResponse response = complaintService.getComplaintById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.ofSuccess(response));
    }

    @GetMapping("/{id}/activities")
    public ResponseEntity<ApiResponse<List<ComplaintActivityResponse>>> getComplaintActivities(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<ComplaintActivityResponse> activities = complaintService.getComplaintActivities(id, currentUser);
        return ResponseEntity.ok(ApiResponse.ofSuccess(activities));
    }

    @PostMapping("/{id}/feedback")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> submitFeedback(
            @PathVariable UUID id,
            @Valid @RequestBody SubmitFeedbackRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        FeedbackResponse response = complaintService.submitFeedback(id, request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ofSuccess("Thank you! Your feedback has been submitted.", response));
    }
}
