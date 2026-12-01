package com.resolvehub.controller;

import com.resolvehub.dto.request.AssignComplaintRequest;
import com.resolvehub.dto.request.CreateStaffRequest;
import com.resolvehub.dto.request.UpdatePriorityRequest;
import com.resolvehub.dto.response.ApiResponse;
import com.resolvehub.dto.response.ComplaintResponse;
import com.resolvehub.dto.response.UserResponse;
import com.resolvehub.entity.enums.ComplaintStatus;
import com.resolvehub.entity.enums.Priority;
import com.resolvehub.security.UserPrincipal;
import com.resolvehub.service.ComplaintService;
import com.resolvehub.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final ComplaintService complaintService;
    private final StaffService staffService;

    @GetMapping("/complaints")
    public ResponseEntity<ApiResponse<Page<ComplaintResponse>>> getAllComplaints(
            @RequestParam(required = false) ComplaintStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) UUID staffId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ComplaintResponse> response = complaintService.getAllComplaints(status, priority, categoryId, staffId, search, pageable);
        return ResponseEntity.ok(ApiResponse.ofSuccess(response));
    }

    @PatchMapping("/complaints/{id}/assign")
    public ResponseEntity<ApiResponse<ComplaintResponse>> assignComplaint(
            @PathVariable UUID id,
            @Valid @RequestBody AssignComplaintRequest request,
            @AuthenticationPrincipal UserPrincipal adminUser) {
        ComplaintResponse response = complaintService.assignComplaint(id, request, adminUser);
        return ResponseEntity.ok(ApiResponse.ofSuccess("Complaint assigned successfully", response));
    }

    @PatchMapping("/complaints/{id}/priority")
    public ResponseEntity<ApiResponse<ComplaintResponse>> updatePriority(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePriorityRequest request,
            @AuthenticationPrincipal UserPrincipal adminUser) {
        ComplaintResponse response = complaintService.updatePriority(id, request, adminUser);
        return ResponseEntity.ok(ApiResponse.ofSuccess("Priority updated successfully", response));
    }

    @GetMapping("/staff")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllStaff() {
        return ResponseEntity.ok(ApiResponse.ofSuccess(staffService.getAllStaff()));
    }

    @GetMapping("/staff/active")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getActiveStaff() {
        return ResponseEntity.ok(ApiResponse.ofSuccess(staffService.getActiveStaff()));
    }

    @PostMapping("/staff")
    public ResponseEntity<ApiResponse<UserResponse>> createStaff(@Valid @RequestBody CreateStaffRequest request) {
        UserResponse response = staffService.createStaff(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ofSuccess("Support staff provisioned successfully", response));
    }

    @PatchMapping("/staff/{id}/toggle")
    public ResponseEntity<ApiResponse<UserResponse>> toggleStaffStatus(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ofSuccess("Staff member status toggled", staffService.toggleStaffStatus(id)));
    }
}
