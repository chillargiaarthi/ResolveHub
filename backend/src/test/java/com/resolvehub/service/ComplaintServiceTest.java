package com.resolvehub.service;

import com.resolvehub.dto.request.CreateComplaintRequest;
import com.resolvehub.dto.request.SubmitFeedbackRequest;
import com.resolvehub.dto.request.UpdateStatusRequest;
import com.resolvehub.dto.response.ComplaintResponse;
import com.resolvehub.dto.response.FeedbackResponse;
import com.resolvehub.entity.Category;
import com.resolvehub.entity.Complaint;
import com.resolvehub.entity.Feedback;
import com.resolvehub.entity.User;
import com.resolvehub.entity.enums.ComplaintStatus;
import com.resolvehub.entity.enums.Priority;
import com.resolvehub.entity.enums.RoleName;
import com.resolvehub.exception.BadRequestException;
import com.resolvehub.exception.UnauthorizedException;
import com.resolvehub.repository.*;
import com.resolvehub.security.UserPrincipal;
import com.resolvehub.service.impl.ComplaintServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComplaintServiceTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ComplaintActivityRepository activityRepository;

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private SlaService slaService;

    @InjectMocks
    private ComplaintServiceImpl complaintService;

    private User customer;
    private User otherCustomer;
    private User staff;
    private Category category;
    private Complaint complaint;

    @BeforeEach
    void setUp() {
        customer = User.builder()
                .id(UUID.randomUUID())
                .email("alice@example.com")
                .fullName("Alice Wonderland")
                .role(RoleName.ROLE_CUSTOMER)
                .isActive(true)
                .build();

        otherCustomer = User.builder()
                .id(UUID.randomUUID())
                .email("bob@example.com")
                .fullName("Bob Builder")
                .role(RoleName.ROLE_CUSTOMER)
                .isActive(true)
                .build();

        staff = User.builder()
                .id(UUID.randomUUID())
                .email("support@resolvehub.com")
                .fullName("Support Agent")
                .role(RoleName.ROLE_SUPPORT_STAFF)
                .isActive(true)
                .build();

        category = Category.builder()
                .id(1L)
                .name("Technical Issue")
                .defaultSlaHours(24)
                .isActive(true)
                .build();

        complaint = Complaint.builder()
                .id(UUID.randomUUID())
                .ticketNumber("RH-2026-001001")
                .customer(customer)
                .category(category)
                .assignedStaff(staff)
                .title("Cannot login to portal")
                .description("Login throws error 500 continuously")
                .priority(Priority.HIGH)
                .status(ComplaintStatus.IN_PROGRESS)
                .slaDueAt(OffsetDateTime.now().plusHours(12))
                .createdAt(OffsetDateTime.now())
                .build();
    }

    @Test
    void testCreateComplaint_Success() {
        CreateComplaintRequest request = CreateComplaintRequest.builder()
                .categoryId(1L)
                .title("Cannot login to portal")
                .description("Login throws error 500 continuously")
                .priority(Priority.HIGH)
                .build();

        when(userRepository.findById(customer.getId())).thenReturn(Optional.of(customer));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(complaintRepository.generateTicketNumber()).thenReturn("RH-2026-001001");
        when(slaService.calculateSlaDueAt(eq(category), eq(Priority.HIGH), any())).thenReturn(OffsetDateTime.now().plusHours(12));
        when(complaintRepository.save(any(Complaint.class))).thenReturn(complaint);

        ComplaintResponse response = complaintService.createComplaint(request, customer.getId());

        assertNotNull(response);
        assertEquals("RH-2026-001001", response.getTicketNumber());
        assertEquals(ComplaintStatus.IN_PROGRESS, response.getStatus());
        verify(activityRepository).save(any());
        verify(notificationService).sendNotification(eq(customer), any(), anyString(), anyString(), any());
    }

    @Test
    void testGetComplaintById_CustomerIsolation_ThrowsUnauthorizedException() {
        when(complaintRepository.findById(complaint.getId())).thenReturn(Optional.of(complaint));

        UserPrincipal bobPrincipal = new UserPrincipal(
                otherCustomer.getId(),
                otherCustomer.getEmail(),
                "pass",
                otherCustomer.getFullName(),
                RoleName.ROLE_CUSTOMER,
                true,
                Collections.emptyList()
        );

        assertThrows(UnauthorizedException.class, () ->
                complaintService.getComplaintById(complaint.getId(), bobPrincipal)
        );
    }

    @Test
    void testGetComplaintById_AssignedStaff_SuccessIncludesCustomerEmail() {
        when(complaintRepository.findById(complaint.getId())).thenReturn(Optional.of(complaint));
        when(feedbackRepository.findByComplaintId(complaint.getId())).thenReturn(Optional.empty());

        UserPrincipal staffPrincipal = new UserPrincipal(
                staff.getId(),
                staff.getEmail(),
                "pass",
                staff.getFullName(),
                RoleName.ROLE_SUPPORT_STAFF,
                true,
                Collections.emptyList()
        );

        ComplaintResponse response = complaintService.getComplaintById(complaint.getId(), staffPrincipal);

        assertNotNull(response);
        assertEquals("alice@example.com", response.getCustomerEmail());
        assertEquals("Alice Wonderland", response.getCustomerName());
        assertEquals("Login throws error 500 continuously", response.getDescription());
    }

    @Test
    void testGetComplaintById_OtherStaff_ThrowsUnauthorizedException() {
        when(complaintRepository.findById(complaint.getId())).thenReturn(Optional.of(complaint));

        UserPrincipal otherStaffPrincipal = new UserPrincipal(
                UUID.randomUUID(),
                "other.staff@resolvehub.com",
                "pass",
                "Other Engineer",
                RoleName.ROLE_SUPPORT_STAFF,
                true,
                Collections.emptyList()
        );

        assertThrows(UnauthorizedException.class, () ->
                complaintService.getComplaintById(complaint.getId(), otherStaffPrincipal)
        );
    }

    @Test
    void testGetComplaintById_Admin_Success() {
        when(complaintRepository.findById(complaint.getId())).thenReturn(Optional.of(complaint));
        when(feedbackRepository.findByComplaintId(complaint.getId())).thenReturn(Optional.empty());

        UserPrincipal adminPrincipal = new UserPrincipal(
                UUID.randomUUID(),
                "admin@resolvehub.com",
                "pass",
                "Lead Admin",
                RoleName.ROLE_ADMIN,
                true,
                Collections.emptyList()
        );

        ComplaintResponse response = complaintService.getComplaintById(complaint.getId(), adminPrincipal);

        assertNotNull(response);
        assertEquals("RH-2026-001001", response.getTicketNumber());
        assertEquals("alice@example.com", response.getCustomerEmail());
    }

    @Test
    void testUpdateStatus_ToResolved_SetsResolvedAtTimestamp() {
        UpdateStatusRequest request = UpdateStatusRequest.builder()
                .status(ComplaintStatus.RESOLVED)
                .resolutionNotes("Reset user session in cache")
                .comment("Tested and verified")
                .build();

        when(complaintRepository.findById(complaint.getId())).thenReturn(Optional.of(complaint));
        when(userRepository.findById(staff.getId())).thenReturn(Optional.of(staff));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(i -> i.getArgument(0));

        UserPrincipal staffPrincipal = new UserPrincipal(
                staff.getId(),
                staff.getEmail(),
                "pass",
                staff.getFullName(),
                RoleName.ROLE_SUPPORT_STAFF,
                true,
                Collections.emptyList()
        );

        ComplaintResponse response = complaintService.updateStatus(complaint.getId(), request, staffPrincipal);

        assertNotNull(response);
        assertEquals(ComplaintStatus.RESOLVED, response.getStatus());
        assertNotNull(complaint.getResolvedAt(), "resolved_at must be populated on resolution");
        assertEquals("Reset user session in cache", complaint.getResolutionNotes());
        verify(activityRepository).save(any());
    }

    @Test
    void testSubmitFeedback_MustBeResolvedOrClosed() {
        SubmitFeedbackRequest request = SubmitFeedbackRequest.builder()
                .rating(5)
                .comments("Excellent quick service!")
                .build();

        // Complaint is IN_PROGRESS (not resolved yet)
        when(complaintRepository.findById(complaint.getId())).thenReturn(Optional.of(complaint));

        assertThrows(BadRequestException.class, () ->
                complaintService.submitFeedback(complaint.getId(), request, customer.getId())
        );
    }

    @Test
    void testSubmitFeedback_SuccessWhenResolved() {
        complaint.setStatus(ComplaintStatus.RESOLVED);
        complaint.setResolvedAt(OffsetDateTime.now());

        SubmitFeedbackRequest request = SubmitFeedbackRequest.builder()
                .rating(5)
                .comments("Excellent quick service!")
                .build();

        when(complaintRepository.findById(complaint.getId())).thenReturn(Optional.of(complaint));
        when(userRepository.findById(customer.getId())).thenReturn(Optional.of(customer));
        when(feedbackRepository.existsByComplaintId(complaint.getId())).thenReturn(false);

        Feedback savedFeedback = Feedback.builder()
                .id(1L)
                .complaint(complaint)
                .customer(customer)
                .rating(5)
                .comments("Excellent quick service!")
                .createdAt(OffsetDateTime.now())
                .build();

        when(feedbackRepository.save(any(Feedback.class))).thenReturn(savedFeedback);

        FeedbackResponse response = complaintService.submitFeedback(complaint.getId(), request, customer.getId());

        assertNotNull(response);
        assertEquals(5, response.getRating());
        assertEquals("Excellent quick service!", response.getComments());
        verify(feedbackRepository).save(any());
    }
}
