package com.resolvehub.service;

import com.resolvehub.dto.request.*;
import com.resolvehub.dto.response.ComplaintActivityResponse;
import com.resolvehub.dto.response.ComplaintResponse;
import com.resolvehub.dto.response.FeedbackResponse;
import com.resolvehub.entity.enums.ComplaintStatus;
import com.resolvehub.entity.enums.Priority;
import com.resolvehub.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ComplaintService {
    ComplaintResponse createComplaint(CreateComplaintRequest request, UUID customerId);
    ComplaintResponse getComplaintById(UUID complaintId, UserPrincipal currentUser);
    List<ComplaintResponse> getCustomerComplaints(UUID customerId);
    List<ComplaintResponse> getStaffComplaints(UUID staffId);
    Page<ComplaintResponse> getAllComplaints(ComplaintStatus status, Priority priority, Long categoryId, UUID staffId, String search, Pageable pageable);
    ComplaintResponse assignComplaint(UUID complaintId, AssignComplaintRequest request, UserPrincipal adminUser);
    ComplaintResponse updateStatus(UUID complaintId, UpdateStatusRequest request, UserPrincipal currentUser);
    ComplaintResponse updatePriority(UUID complaintId, UpdatePriorityRequest request, UserPrincipal adminUser);
    FeedbackResponse submitFeedback(UUID complaintId, SubmitFeedbackRequest request, UUID customerId);
    List<ComplaintActivityResponse> getComplaintActivities(UUID complaintId, UserPrincipal currentUser);
}
