package com.resolvehub.service.impl;

import com.resolvehub.dto.request.*;
import com.resolvehub.dto.response.ComplaintActivityResponse;
import com.resolvehub.dto.response.ComplaintResponse;
import com.resolvehub.dto.response.FeedbackResponse;
import com.resolvehub.entity.*;
import com.resolvehub.entity.enums.*;
import com.resolvehub.exception.BadRequestException;
import com.resolvehub.exception.ResourceNotFoundException;
import com.resolvehub.exception.UnauthorizedException;
import com.resolvehub.repository.*;
import com.resolvehub.security.UserPrincipal;
import com.resolvehub.service.ComplaintService;
import com.resolvehub.service.NotificationService;
import com.resolvehub.service.SlaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ComplaintActivityRepository activityRepository;
    private final FeedbackRepository feedbackRepository;
    private final NotificationService notificationService;
    private final SlaService slaService;

    @Override
    @Transactional
    public ComplaintResponse createComplaint(CreateComplaintRequest request, UUID customerId) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        if (!category.getIsActive()) {
            throw new BadRequestException("Selected category is currently inactive");
        }

        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime slaDueAt = slaService.calculateSlaDueAt(category, request.getPriority(), now);
        String ticketNumber = complaintRepository.generateTicketNumber();

        Complaint complaint = Complaint.builder()
                .ticketNumber(ticketNumber)
                .customer(customer)
                .category(category)
                .title(request.getTitle().trim())
                .description(request.getDescription().trim())
                .priority(request.getPriority())
                .status(ComplaintStatus.SUBMITTED)
                .slaDueAt(slaDueAt)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Complaint savedComplaint = complaintRepository.save(complaint);

        // Record Activity: TICKET_CREATED
        ComplaintActivity activity = ComplaintActivity.builder()
                .complaint(savedComplaint)
                .actor(customer)
                .activityType(ActivityType.TICKET_CREATED)
                .newValue(ComplaintStatus.SUBMITTED.name())
                .comment("Complaint submitted with priority: " + request.getPriority())
                .createdAt(now)
                .build();
        activityRepository.save(activity);

        // In-App Notification to Customer
        notificationService.sendNotification(
                customer,
                savedComplaint,
                "Ticket Submitted: " + savedComplaint.getTicketNumber(),
                "Your ticket '" + savedComplaint.getTitle() + "' has been successfully registered. Target resolution time is set according to our SLA.",
                NotificationType.STATUS_CHANGE
        );

        return ComplaintResponse.fromEntity(savedComplaint, null);
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintById(UUID complaintId, UserPrincipal currentUser) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

        validateComplaintAccess(complaint, currentUser);

        FeedbackResponse feedback = feedbackRepository.findByComplaintId(complaintId)
                .map(FeedbackResponse::fromEntity)
                .orElse(null);

        return ComplaintResponse.fromEntity(complaint, feedback);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getCustomerComplaints(UUID customerId) {
        return complaintRepository.findAllByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(complaint -> {
                    FeedbackResponse feedback = feedbackRepository.findByComplaintId(complaint.getId())
                            .map(FeedbackResponse::fromEntity)
                            .orElse(null);
                    return ComplaintResponse.fromEntity(complaint, feedback);
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponse> getStaffComplaints(UUID staffId) {
        return complaintRepository.findAllByAssignedStaffIdOrderByCreatedAtDesc(staffId).stream()
                .map(complaint -> {
                    FeedbackResponse feedback = feedbackRepository.findByComplaintId(complaint.getId())
                            .map(FeedbackResponse::fromEntity)
                            .orElse(null);
                    return ComplaintResponse.fromEntity(complaint, feedback);
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplaintResponse> getAllComplaints(ComplaintStatus status,
                                                   Priority priority,
                                                   Long categoryId,
                                                   UUID staffId,
                                                   String search,
                                                   Pageable pageable) {
        String trimmedSearch = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        return complaintRepository.findWithFilters(status, priority, categoryId, staffId, trimmedSearch, pageable)
                .map(complaint -> {
                    FeedbackResponse feedback = feedbackRepository.findByComplaintId(complaint.getId())
                            .map(FeedbackResponse::fromEntity)
                            .orElse(null);
                    return ComplaintResponse.fromEntity(complaint, feedback);
                });
    }

    @Override
    @Transactional
    public ComplaintResponse assignComplaint(UUID complaintId, AssignComplaintRequest request, UserPrincipal adminUser) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

        User staff = userRepository.findById(request.getStaffId())
                .orElseThrow(() -> new ResourceNotFoundException("Support staff not found with id: " + request.getStaffId()));

        if (staff.getRole() != RoleName.ROLE_SUPPORT_STAFF) {
            throw new BadRequestException("Assigned user must have the SUPPORT_STAFF role");
        }

        if (!staff.getIsActive()) {
            throw new BadRequestException("Cannot assign ticket to an inactive staff member");
        }

        User previousStaff = complaint.getAssignedStaff();
        String oldStaffName = previousStaff != null ? previousStaff.getFullName() : "Unassigned";
        ActivityType activityType = previousStaff != null ? ActivityType.STAFF_REASSIGNED : ActivityType.STAFF_ASSIGNED;

        complaint.setAssignedStaff(staff);
        if (complaint.getStatus() == ComplaintStatus.SUBMITTED) {
            complaint.setStatus(ComplaintStatus.ASSIGNED);
        }
        complaint.setUpdatedAt(OffsetDateTime.now());

        Complaint updatedComplaint = complaintRepository.save(complaint);

        // Audit Trail
        User admin = userRepository.findById(adminUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        ComplaintActivity activity = ComplaintActivity.builder()
                .complaint(updatedComplaint)
                .actor(admin)
                .activityType(activityType)
                .oldValue(oldStaffName)
                .newValue(staff.getFullName())
                .comment(request.getComment() != null ? request.getComment().trim() : "Assigned by " + admin.getFullName())
                .build();
        activityRepository.save(activity);

        // Notify Staff
        notificationService.sendNotification(
                staff,
                updatedComplaint,
                "Ticket Assigned: " + updatedComplaint.getTicketNumber(),
                "You have been assigned ticket '" + updatedComplaint.getTitle() + "' with priority " + updatedComplaint.getPriority(),
                NotificationType.ASSIGNMENT
        );

        // Notify Customer
        notificationService.sendNotification(
                updatedComplaint.getCustomer(),
                updatedComplaint,
                "Support Engineer Assigned: " + updatedComplaint.getTicketNumber(),
                "Your ticket has been assigned to support engineer " + staff.getFullName() + ".",
                NotificationType.ASSIGNMENT
        );

        FeedbackResponse feedback = feedbackRepository.findByComplaintId(complaintId)
                .map(FeedbackResponse::fromEntity)
                .orElse(null);

        return ComplaintResponse.fromEntity(updatedComplaint, feedback);
    }

    @Override
    @Transactional
    public ComplaintResponse updateStatus(UUID complaintId, UpdateStatusRequest request, UserPrincipal currentUser) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

        User actor = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // If staff, verify they are assigned to this ticket (or admin can update any ticket)
        if (currentUser.getRole() == RoleName.ROLE_SUPPORT_STAFF) {
            if (complaint.getAssignedStaff() == null || !complaint.getAssignedStaff().getId().equals(currentUser.getId())) {
                throw new UnauthorizedException("You can only update complaints assigned directly to you");
            }
        } else if (currentUser.getRole() == RoleName.ROLE_CUSTOMER) {
            throw new UnauthorizedException("Customers cannot directly change ticket status");
        }

        ComplaintStatus oldStatus = complaint.getStatus();
        ComplaintStatus newStatus = request.getStatus();

        if (oldStatus == newStatus) {
            throw new BadRequestException("Ticket is already in status: " + newStatus);
        }

        OffsetDateTime now = OffsetDateTime.now();
        complaint.setStatus(newStatus);
        complaint.setUpdatedAt(now);

        // Enforce valid resolved_at timestamps for RESOLVED and CLOSED complaints
        if (newStatus == ComplaintStatus.RESOLVED) {
            complaint.setResolvedAt(now);
            if (request.getResolutionNotes() != null && !request.getResolutionNotes().trim().isEmpty()) {
                complaint.setResolutionNotes(request.getResolutionNotes().trim());
            }
        } else if (newStatus == ComplaintStatus.CLOSED) {
            if (complaint.getResolvedAt() == null) {
                complaint.setResolvedAt(now);
            }
            complaint.setClosedAt(now);
        }

        Complaint updatedComplaint = complaintRepository.save(complaint);

        // Audit Trail
        ActivityType activityType = (newStatus == ComplaintStatus.RESOLVED) ? ActivityType.RESOLVED
                : (newStatus == ComplaintStatus.CLOSED) ? ActivityType.CLOSED
                : ActivityType.STATUS_CHANGED;

        String auditComment = request.getComment();
        if (newStatus == ComplaintStatus.RESOLVED && request.getResolutionNotes() != null) {
            auditComment = (auditComment != null ? auditComment + " | " : "") + "Resolution: " + request.getResolutionNotes();
        }

        ComplaintActivity activity = ComplaintActivity.builder()
                .complaint(updatedComplaint)
                .actor(actor)
                .activityType(activityType)
                .oldValue(oldStatus.name())
                .newValue(newStatus.name())
                .comment(auditComment)
                .build();
        activityRepository.save(activity);

        // In-App Notification to Customer
        String notificationMsg;
        NotificationType notifType;
        if (newStatus == ComplaintStatus.RESOLVED) {
            notificationMsg = "Your ticket '" + updatedComplaint.getTitle() + "' has been resolved. Please rate your experience.";
            notifType = NotificationType.RESOLUTION;
        } else {
            notificationMsg = "Your ticket '" + updatedComplaint.getTitle() + "' status changed from " + oldStatus + " to " + newStatus + ".";
            notifType = NotificationType.STATUS_CHANGE;
        }

        notificationService.sendNotification(
                updatedComplaint.getCustomer(),
                updatedComplaint,
                "Ticket Status: " + updatedComplaint.getTicketNumber() + " is " + newStatus,
                notificationMsg,
                notifType
        );

        FeedbackResponse feedback = feedbackRepository.findByComplaintId(complaintId)
                .map(FeedbackResponse::fromEntity)
                .orElse(null);

        return ComplaintResponse.fromEntity(updatedComplaint, feedback);
    }

    @Override
    @Transactional
    public ComplaintResponse updatePriority(UUID complaintId, UpdatePriorityRequest request, UserPrincipal adminUser) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

        Priority oldPriority = complaint.getPriority();
        Priority newPriority = request.getPriority();

        if (oldPriority == newPriority) {
            throw new BadRequestException("Complaint priority is already set to: " + newPriority);
        }

        OffsetDateTime now = OffsetDateTime.now();
        complaint.setPriority(newPriority);
        // Recalculate SLA due date based on new priority multiplier
        complaint.setSlaDueAt(slaService.calculateSlaDueAt(complaint.getCategory(), newPriority, complaint.getCreatedAt()));
        complaint.setUpdatedAt(now);

        Complaint updatedComplaint = complaintRepository.save(complaint);

        User admin = userRepository.findById(adminUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        ComplaintActivity activity = ComplaintActivity.builder()
                .complaint(updatedComplaint)
                .actor(admin)
                .activityType(ActivityType.PRIORITY_CHANGED)
                .oldValue(oldPriority.name())
                .newValue(newPriority.name())
                .comment(request.getComment() != null ? request.getComment() : "Priority updated by Admin")
                .build();
        activityRepository.save(activity);

        // Notify Customer and Assigned Staff
        String msg = "Ticket " + updatedComplaint.getTicketNumber() + " priority was changed from " + oldPriority + " to " + newPriority + ".";
        notificationService.sendNotification(updatedComplaint.getCustomer(), updatedComplaint, "Priority Changed: " + updatedComplaint.getTicketNumber(), msg, NotificationType.STATUS_CHANGE);
        if (updatedComplaint.getAssignedStaff() != null) {
            notificationService.sendNotification(updatedComplaint.getAssignedStaff(), updatedComplaint, "Priority Changed: " + updatedComplaint.getTicketNumber(), msg, NotificationType.STATUS_CHANGE);
        }

        FeedbackResponse feedback = feedbackRepository.findByComplaintId(complaintId)
                .map(FeedbackResponse::fromEntity)
                .orElse(null);

        return ComplaintResponse.fromEntity(updatedComplaint, feedback);
    }

    @Override
    @Transactional
    public FeedbackResponse submitFeedback(UUID complaintId, SubmitFeedbackRequest request, UUID customerId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

        if (!complaint.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedException("You can only submit feedback for your own complaints");
        }

        if (complaint.getStatus() != ComplaintStatus.RESOLVED && complaint.getStatus() != ComplaintStatus.CLOSED) {
            throw new BadRequestException("Feedback can only be submitted once the complaint is RESOLVED or CLOSED");
        }

        if (feedbackRepository.existsByComplaintId(complaintId)) {
            throw new BadRequestException("Feedback has already been submitted for this complaint");
        }

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Feedback feedback = Feedback.builder()
                .complaint(complaint)
                .customer(customer)
                .rating(request.getRating())
                .comments(request.getComments() != null ? request.getComments().trim() : null)
                .build();

        Feedback savedFeedback = feedbackRepository.save(feedback);

        // Record Audit Activity
        ComplaintActivity activity = ComplaintActivity.builder()
                .complaint(complaint)
                .actor(customer)
                .activityType(ActivityType.FEEDBACK_SUBMITTED)
                .newValue(String.valueOf(request.getRating()) + " Stars")
                .comment(request.getComments())
                .build();
        activityRepository.save(activity);

        // Notify Staff Member
        if (complaint.getAssignedStaff() != null) {
            notificationService.sendNotification(
                    complaint.getAssignedStaff(),
                    complaint,
                    "Customer Feedback Received (" + request.getRating() + "/5 Stars)",
                    "Customer left a " + request.getRating() + "-star rating for ticket " + complaint.getTicketNumber() + ".",
                    NotificationType.FEEDBACK
            );
        }

        return FeedbackResponse.fromEntity(savedFeedback);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintActivityResponse> getComplaintActivities(UUID complaintId, UserPrincipal currentUser) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

        validateComplaintAccess(complaint, currentUser);

        return activityRepository.findAllByComplaintIdOrderByCreatedAtAsc(complaintId).stream()
                .map(ComplaintActivityResponse::fromEntity)
                .toList();
    }

    private void validateComplaintAccess(Complaint complaint, UserPrincipal currentUser) {
        if (currentUser.getRole() == RoleName.ROLE_CUSTOMER) {
            if (!complaint.getCustomer().getId().equals(currentUser.getId())) {
                throw new UnauthorizedException("You do not have permission to view this complaint");
            }
        } else if (currentUser.getRole() == RoleName.ROLE_SUPPORT_STAFF) {
            if (complaint.getAssignedStaff() == null || !complaint.getAssignedStaff().getId().equals(currentUser.getId())) {
                throw new UnauthorizedException("You do not have permission to view complaints not assigned to you");
            }
        }
    }
}
