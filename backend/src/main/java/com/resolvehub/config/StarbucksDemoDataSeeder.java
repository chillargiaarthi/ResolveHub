package com.resolvehub.config;

import com.resolvehub.entity.*;
import com.resolvehub.entity.enums.*;
import com.resolvehub.repository.*;
import com.resolvehub.service.SlaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;

/**
 * Starbucks Academic Demo Environment Seeder.
 * Provisions:
 * - 1 System Administrator
 * - 4 Dedicated Support Staff Members (Rewards, Technical, Store Ops, Billing)
 * - 5 Realistic Customer Profiles
 * - Exactly 120 Starbucks Complaint Tickets (5 customers × 6 categories × 4 priorities)
 * - Realistic Activity Audit Trails, In-App Notifications & Customer Feedback
 *
 * Idempotency Guarantees:
 * - Safe for repeated restarts.
 * - Does not overwrite existing passwords or delete user-created records.
 * - Does not touch database sequences or truncate tables.
 */
@Component
@Order(2)
@RequiredArgsConstructor
@Slf4j
public class StarbucksDemoDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ComplaintRepository complaintRepository;
    private final ComplaintActivityRepository activityRepository;
    private final FeedbackRepository feedbackRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final SlaService slaService;

    @Value("${app.demo.enabled:true}")
    private boolean demoEnabled;

    @Value("${app.demo.default-password:Password123!}")
    private String demoPassword;

    @Override
    @Transactional
    public void run(String... args) {
        if (!demoEnabled) {
            log.info("Demo data seeding is disabled (app.demo.enabled=false).");
            return;
        }

        // Idempotency check: if the first demo ticket already exists, skip seeding
        if (complaintRepository.findByTicketNumber("SBX-2026-000001").isPresent()) {
            log.info("Starbucks demo dataset is already seeded. Skipping seeder.");
            return;
        }

        log.info("Beginning Starbucks Demo Company Environment initialization...");

        // 1. Seed Demo Accounts
        Map<String, User> demoUsers = seedDemoUsers();

        // 2. Fetch Active Categories
        Map<String, Category> categoryMap = new HashMap<>();
        categoryRepository.findAll().forEach(cat -> categoryMap.put(cat.getName(), cat));

        if (categoryMap.size() < 6) {
            log.warn("Categories incomplete in database. Found {} categories.", categoryMap.size());
            return;
        }

        // 3. Seed Exactly 120 Demo Tickets
        seedDemoTickets(demoUsers, categoryMap);

        log.info("Starbucks Demo Environment successfully initialized with 10 accounts and 120 tickets!");
    }

    private Map<String, User> seedDemoUsers() {
        Map<String, User> users = new HashMap<>();
        String encodedPassword = passwordEncoder.encode(demoPassword);

        // 1. System Administrator
        users.put("admin", getOrCreateUser(
                "admin@demo.resolvehub.com",
                "Marcus Vance",
                "+1-555-0100",
                RoleName.ROLE_ADMIN,
                encodedPassword
        ));

        // 2. Support Staff Members (4 Distinct Specializations)
        users.put("staff_rewards", getOrCreateUser(
                "rewards.support@demo.resolvehub.com",
                "Elena Rostova",
                "+1-555-0111",
                RoleName.ROLE_SUPPORT_STAFF,
                encodedPassword
        ));

        users.put("staff_tech", getOrCreateUser(
                "tech.support@demo.resolvehub.com",
                "David Kim",
                "+1-555-0112",
                RoleName.ROLE_SUPPORT_STAFF,
                encodedPassword
        ));

        users.put("staff_store", getOrCreateUser(
                "store.ops@demo.resolvehub.com",
                "Sarah Jenkins",
                "+1-555-0113",
                RoleName.ROLE_SUPPORT_STAFF,
                encodedPassword
        ));

        users.put("staff_billing", getOrCreateUser(
                "billing.support@demo.resolvehub.com",
                "Michael Chang",
                "+1-555-0114",
                RoleName.ROLE_SUPPORT_STAFF,
                encodedPassword
        ));

        // 3. Customer Accounts (5 Profiles)
        users.put("cust_1", getOrCreateUser(
                "sophia.martinez@demo.resolvehub.com",
                "Sophia Martinez",
                "+1-555-0121",
                RoleName.ROLE_CUSTOMER,
                encodedPassword
        ));

        users.put("cust_2", getOrCreateUser(
                "liam.chen@demo.resolvehub.com",
                "Liam Chen",
                "+1-555-0122",
                RoleName.ROLE_CUSTOMER,
                encodedPassword
        ));

        users.put("cust_3", getOrCreateUser(
                "olivia.taylor@demo.resolvehub.com",
                "Olivia Taylor",
                "+1-555-0123",
                RoleName.ROLE_CUSTOMER,
                encodedPassword
        ));

        users.put("cust_4", getOrCreateUser(
                "noah.patel@demo.resolvehub.com",
                "Noah Patel",
                "+1-555-0124",
                RoleName.ROLE_CUSTOMER,
                encodedPassword
        ));

        users.put("cust_5", getOrCreateUser(
                "emma.wilson@demo.resolvehub.com",
                "Emma Wilson",
                "+1-555-0125",
                RoleName.ROLE_CUSTOMER,
                encodedPassword
        ));

        return users;
    }

    private User getOrCreateUser(String email, String fullName, String phone, RoleName role, String passwordHash) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = User.builder()
                    .email(email)
                    .fullName(fullName)
                    .phone(phone)
                    .role(role)
                    .passwordHash(passwordHash)
                    .isActive(true)
                    .build();
            return userRepository.save(newUser);
        });
    }

    private void seedDemoTickets(Map<String, User> users, Map<String, Category> categoryMap) {
        User admin = users.get("admin");
        User staffRewards = users.get("staff_rewards");
        User staffTech = users.get("staff_tech");
        User staffStore = users.get("staff_store");
        User staffBilling = users.get("staff_billing");

        User[] customers = new User[] {
                users.get("cust_1"),
                users.get("cust_2"),
                users.get("cust_3"),
                users.get("cust_4"),
                users.get("cust_5")
        };

        String[] categoryNames = new String[] {
                "Technical Issue / Bug",
                "Billing & Invoicing",
                "Account & Access Security",
                "Service Outage / Critical Incident",
                "Hardware & Equipment",
                "General Inquiry & Feedback"
        };

        Priority[] priorities = new Priority[] {
                Priority.LOW,
                Priority.MEDIUM,
                Priority.HIGH,
                Priority.URGENT
        };

        OffsetDateTime now = OffsetDateTime.now();
        int ticketCounter = 1;

        // Loop: 5 customers × 6 categories × 4 priorities = 120 tickets
        for (int custIdx = 0; custIdx < customers.length; custIdx++) {
            User customer = customers[custIdx];

            for (int catIdx = 0; catIdx < categoryNames.length; catIdx++) {
                String catName = categoryNames[catIdx];
                Category category = categoryMap.get(catName);

                for (int prioIdx = 0; prioIdx < priorities.length; prioIdx++) {
                    Priority priority = priorities[prioIdx];
                    String ticketNumber = String.format("SBX-2026-%06d", ticketCounter);

                    // Determine lifecycle state from balanced distribution index (0 to 119)
                    int distIndex = ticketCounter - 1;
                    ComplaintStatus status;
                    boolean isLateOrOverdue;

                    // Distribution Plan (120 total):
                    // 0-39 (40 tickets): RESOLVED (30 on time, 10 late)
                    // 40-69 (30 tickets): CLOSED (24 on time, 6 late)
                    // 70-94 (25 tickets): IN_PROGRESS (18 on track, 7 overdue)
                    // 95-109 (15 tickets): ASSIGNED (11 on track, 4 overdue)
                    // 110-119 (10 tickets): SUBMITTED (8 on track, 2 overdue)
                    if (distIndex < 40) {
                        status = ComplaintStatus.RESOLVED;
                        isLateOrOverdue = (distIndex % 4 == 0); // 10 late, 30 on time
                    } else if (distIndex < 70) {
                        status = ComplaintStatus.CLOSED;
                        isLateOrOverdue = (distIndex % 5 == 0); // 6 late, 24 on time
                    } else if (distIndex < 95) {
                        status = ComplaintStatus.IN_PROGRESS;
                        isLateOrOverdue = (distIndex % 4 == 0); // 7 overdue, 18 on track
                    } else if (distIndex < 110) {
                        status = ComplaintStatus.ASSIGNED;
                        isLateOrOverdue = (distIndex % 4 == 0); // 4 overdue, 11 on track
                    } else {
                        status = ComplaintStatus.SUBMITTED;
                        isLateOrOverdue = (distIndex == 112 || distIndex == 117); // 2 overdue, 8 on track
                    }

                    // Assign appropriate staff based on specialization
                    User assignedStaff = null;
                    if (status != ComplaintStatus.SUBMITTED) {
                        switch (catName) {
                            case "Technical Issue / Bug":
                                assignedStaff = staffTech;
                                break;
                            case "Billing & Invoicing":
                                assignedStaff = staffBilling;
                                break;
                            case "Account & Access Security":
                                assignedStaff = (ticketCounter % 2 == 0) ? staffRewards : staffTech;
                                break;
                            case "Service Outage / Critical Incident":
                                assignedStaff = staffTech;
                                break;
                            case "Hardware & Equipment":
                                assignedStaff = staffStore;
                                break;
                            case "General Inquiry & Feedback":
                            default:
                                assignedStaff = (ticketCounter % 2 == 0) ? staffStore : staffRewards;
                                break;
                        }
                    }

                    OffsetDateTime createdAt;
                    OffsetDateTime slaDueAt;
                    OffsetDateTime resolvedAt = null;
                    OffsetDateTime closedAt = null;
                    String resolutionNotes = null;

                    if (status == ComplaintStatus.RESOLVED || status == ComplaintStatus.CLOSED) {
                        // Historical tickets spread across past 15 to 45 days
                        long daysAgo = 45 - (ticketCounter * 30 / 72);
                        createdAt = now.minusDays(daysAgo).minusHours((ticketCounter % 12) + 1);
                        slaDueAt = slaService.calculateSlaDueAt(category, priority, createdAt);

                        if (isLateOrOverdue) {
                            resolvedAt = slaDueAt.plusHours(2 + (ticketCounter % 8));
                        } else {
                            long totalMinutes = java.time.Duration.between(createdAt, slaDueAt).toMinutes();
                            resolvedAt = createdAt.plusMinutes(Math.max(30, totalMinutes / 2));
                        }

                        if (status == ComplaintStatus.CLOSED) {
                            closedAt = resolvedAt.plusHours(12);
                        }

                        resolutionNotes = getRealisticResolutionNotes(catName, assignedStaff != null ? assignedStaff.getFullName() : "Support Agent");
                    } else if (isLateOrOverdue) {
                        // Active Overdue: created 3-5 days ago, SLA expired 4-24 hours ago
                        long overdueHours = 4 + (ticketCounter % 18);
                        slaDueAt = now.minusHours(overdueHours);
                        int baseHours = category.getDefaultSlaHours() != null ? category.getDefaultSlaHours() : 48;
                        long totalSlaMinutes = Math.round(baseHours * priority.getSlaMultiplier() * 60);
                        createdAt = slaDueAt.minusMinutes(totalSlaMinutes);
                    } else {
                        // Active On-Track: created recently, SLA expires in the future
                        double remainingFraction = 0.35 + ((ticketCounter % 5) * 0.1);
                        int baseHours = category.getDefaultSlaHours() != null ? category.getDefaultSlaHours() : 48;
                        long totalSlaMinutes = Math.round(baseHours * priority.getSlaMultiplier() * 60);
                        long remainingMinutes = Math.max(120, Math.round(totalSlaMinutes * remainingFraction));
                        slaDueAt = now.plusMinutes(remainingMinutes);
                        createdAt = slaDueAt.minusMinutes(totalSlaMinutes);
                    }

                    // Generate distinct subject and description
                    String[] titleAndDesc = getRealisticTicketContent(custIdx, catName, priority, ticketCounter);
                    String title = titleAndDesc[0];
                    String description = titleAndDesc[1];

                    Complaint complaint = Complaint.builder()
                            .ticketNumber(ticketNumber)
                            .customer(customer)
                            .category(category)
                            .assignedStaff(assignedStaff)
                            .title(title)
                            .description(description)
                            .priority(priority)
                            .status(status)
                            .slaDueAt(slaDueAt)
                            .resolvedAt(resolvedAt)
                            .closedAt(closedAt)
                            .resolutionNotes(resolutionNotes)
                            .createdAt(createdAt)
                            .updatedAt(resolvedAt != null ? resolvedAt : createdAt)
                            .build();

                    Complaint savedComplaint = complaintRepository.save(complaint);

                    // 4. Create Activity Audit Trail
                    createActivityHistory(savedComplaint, admin, customer, assignedStaff, status, priority, resolutionNotes, createdAt, resolvedAt, closedAt);

                    // 5. Create Customer Feedback for select resolved/closed tickets (~38 tickets)
                    if ((status == ComplaintStatus.RESOLVED || status == ComplaintStatus.CLOSED) && (ticketCounter % 2 == 1)) {
                        createCustomerFeedback(savedComplaint, customer, ticketCounter);
                    }

                    // 6. Create Notifications
                    createDemoNotifications(savedComplaint, customer, assignedStaff, admin, status, isLateOrOverdue, createdAt);

                    ticketCounter++;
                }
            }
        }
    }

    private void createActivityHistory(Complaint complaint, User admin, User customer, User staff,
                                       ComplaintStatus status, Priority priority, String resolutionNotes,
                                       OffsetDateTime createdAt, OffsetDateTime resolvedAt, OffsetDateTime closedAt) {
        // Event 1: TICKET_CREATED
        activityRepository.save(ComplaintActivity.builder()
                .complaint(complaint)
                .actor(customer)
                .activityType(ActivityType.TICKET_CREATED)
                .newValue(ComplaintStatus.SUBMITTED.name())
                .comment("Complaint registered by customer via Starbucks mobile/web channel")
                .createdAt(createdAt)
                .build());

        // Event 2: STAFF_ASSIGNED
        if (staff != null) {
            activityRepository.save(ComplaintActivity.builder()
                    .complaint(complaint)
                    .actor(admin)
                    .activityType(ActivityType.STAFF_ASSIGNED)
                    .oldValue("Unassigned")
                    .newValue(staff.getFullName())
                    .comment("Triaged and assigned to " + staff.getFullName())
                    .createdAt(createdAt.plusMinutes(15))
                    .build());
        }

        // Event 3: STATUS_CHANGED to IN_PROGRESS
        if (status == ComplaintStatus.IN_PROGRESS || status == ComplaintStatus.RESOLVED || status == ComplaintStatus.CLOSED) {
            activityRepository.save(ComplaintActivity.builder()
                    .complaint(complaint)
                    .actor(staff != null ? staff : admin)
                    .activityType(ActivityType.STATUS_CHANGED)
                    .oldValue("ASSIGNED")
                    .newValue("IN_PROGRESS")
                    .comment("Support engineer began investigating ticket")
                    .createdAt(createdAt.plusMinutes(35))
                    .build());
        }

        // Event 4: RESOLVED
        if (status == ComplaintStatus.RESOLVED || status == ComplaintStatus.CLOSED) {
            activityRepository.save(ComplaintActivity.builder()
                    .complaint(complaint)
                    .actor(staff != null ? staff : admin)
                    .activityType(ActivityType.RESOLVED)
                    .oldValue("IN_PROGRESS")
                    .newValue("RESOLVED")
                    .comment("Resolution: " + resolutionNotes)
                    .createdAt(resolvedAt)
                    .build());
        }

        // Event 5: CLOSED
        if (status == ComplaintStatus.CLOSED) {
            activityRepository.save(ComplaintActivity.builder()
                    .complaint(complaint)
                    .actor(customer)
                    .activityType(ActivityType.CLOSED)
                    .oldValue("RESOLVED")
                    .newValue("CLOSED")
                    .comment("Verified by customer and system automatically closed ticket")
                    .createdAt(closedAt)
                    .build());
        }
    }

    private void createCustomerFeedback(Complaint complaint, User customer, int index) {
        int rating = switch (index % 5) {
            case 0 -> 5;
            case 1 -> 5;
            case 2 -> 4;
            case 3 -> 3;
            default -> (index % 7 == 0) ? 2 : (index % 11 == 0 ? 1 : 5);
        };

        String[] comments = new String[] {
                "Starbucks support handled this quickly! My missing Stars were credited to my account.",
                "Thank you for refunding the double charge so promptly.",
                "The barista replacement drink was made to perfection. Great recovery.",
                "Resolved, but took slightly longer than expected during the morning peak hours.",
                "Satisfactory resolution. The technical bug seems fixed after the latest app update.",
                "Clear communication from the agent and my mobile order balance was fully restored.",
                "Issue took multiple follow-ups before the gift card reload was recognized.",
                "Glad the store equipment issue was addressed; the nitro cold brew is running again!"
        };

        Feedback feedback = Feedback.builder()
                .complaint(complaint)
                .customer(customer)
                .rating(rating)
                .comments(comments[index % comments.length])
                .createdAt(complaint.getResolvedAt().plusMinutes(45))
                .build();

        feedbackRepository.save(feedback);

        activityRepository.save(ComplaintActivity.builder()
                .complaint(complaint)
                .actor(customer)
                .activityType(ActivityType.FEEDBACK_SUBMITTED)
                .newValue(rating + " Stars")
                .comment("Customer rated satisfaction: " + rating + "/5 Stars")
                .createdAt(complaint.getResolvedAt().plusMinutes(45))
                .build());
    }

    private void createDemoNotifications(Complaint complaint, User customer, User staff, User admin,
                                         ComplaintStatus status, boolean isOverdue, OffsetDateTime createdAt) {
        // Notification for Customer: Ticket Created
        notificationRepository.save(Notification.builder()
                .recipient(customer)
                .complaint(complaint)
                .title("Ticket Registered: " + complaint.getTicketNumber())
                .message("Your request regarding '" + complaint.getTitle() + "' has been filed with Starbucks Support.")
                .type(NotificationType.STATUS_CHANGE)
                .isRead(true)
                .createdAt(createdAt)
                .build());

        // Notification for Staff: Assignment
        if (staff != null) {
            notificationRepository.save(Notification.builder()
                    .recipient(staff)
                    .complaint(complaint)
                    .title("New Assignment: " + complaint.getTicketNumber())
                    .message("Ticket '" + complaint.getTitle() + "' assigned with " + complaint.getPriority() + " priority.")
                    .type(NotificationType.ASSIGNMENT)
                    .isRead(status == ComplaintStatus.RESOLVED || status == ComplaintStatus.CLOSED)
                    .createdAt(createdAt.plusMinutes(15))
                    .build());
        }

        // Notification for Overdue SLA Breach (with deduplication safety)
        if (isOverdue && (status == ComplaintStatus.IN_PROGRESS || status == ComplaintStatus.ASSIGNED || status == ComplaintStatus.SUBMITTED)) {
            if (staff != null && !notificationRepository.existsByComplaintIdAndType(complaint.getId(), NotificationType.SLA_BREACH)) {
                notificationRepository.save(Notification.builder()
                        .recipient(staff)
                        .complaint(complaint)
                        .title("SLA BREACH ALERT: " + complaint.getTicketNumber())
                        .message("Ticket '" + complaint.getTitle() + "' has breached its SLA deadline and requires immediate escalation.")
                        .type(NotificationType.SLA_BREACH)
                        .isRead(false)
                        .createdAt(complaint.getSlaDueAt())
                        .build());
            }
        }

        // Notification for Customer: Resolution
        if (status == ComplaintStatus.RESOLVED || status == ComplaintStatus.CLOSED) {
            notificationRepository.save(Notification.builder()
                    .recipient(customer)
                    .complaint(complaint)
                    .title("Ticket Resolved: " + complaint.getTicketNumber())
                    .message("Your Starbucks ticket '" + complaint.getTitle() + "' has been resolved. Please rate your experience.")
                    .type(NotificationType.RESOLUTION)
                    .isRead(true)
                    .createdAt(complaint.getResolvedAt())
                    .build());
        }
    }

    private String getRealisticResolutionNotes(String categoryName, String staffName) {
        return switch (categoryName) {
            case "Technical Issue / Bug" ->
                    "Investigated iOS/Android build logs. Cleared server-side session tokens, patched mobile cart synchronization payload, and verified checkout flow. Customer confirmed successful ordering.";
            case "Billing & Invoicing" ->
                    "Audited transaction logs with payment gateway. Confirmed duplicate charge on customer's card. Initiated immediate reversal of $7.85 and credited 50 Bonus Stars as courtesy.";
            case "Account & Access Security" ->
                    "Manually reset two-factor SMS auth counter, re-sent verification challenge to customer's verified mobile device, and unlocked the Starbucks Rewards profile.";
            case "Service Outage / Critical Incident" ->
                    "Incident response executed. Failed database connection pool restarted at regional edge cluster; failover to secondary replica completed. All mobile ordering restored.";
            case "Hardware & Equipment" ->
                    "Dispatched certified field technician to retail location. Replaced high-pressure steam wand gasket and calibrated grinder dose volume on Mastrena II unit.";
            default ->
                    "Provided complete nutritional specification and allergen matrix for seasonal syrup offerings. Noted customer feedback regarding store seating for regional store manager review.";
        };
    }

    private String[] getRealisticTicketContent(int custIdx, String category, Priority priority, int counter) {
        String[] firstNames = new String[]{"Sophia", "Liam", "Olivia", "Noah", "Emma"};
        String customerName = firstNames[custIdx % firstNames.length];

        return switch (category) {
            case "Technical Issue / Bug" -> switch (priority) {
                case LOW -> new String[]{
                        "Minor display font cutoff on receipt screen in Starbucks App v4.32",
                        customerName + " reported that when viewing the e-receipt for a Caffe Mocha, the subtotal line wraps awkwardly on smaller smartphone screens."
                };
                case MEDIUM -> new String[]{
                        "Favorite store selection resets to default location after app restart",
                        customerName + " frequently mobile-orders from the downtown branch, but the Starbucks app continually defaults to the airport branch upon launch."
                };
                case HIGH -> new String[]{
                        "Mobile Order & Pay stuck on infinite spinner during cart checkout",
                        customerName + " was unable to complete an order of two Caramel Macchiatos and egg bites during peak morning commute due to an unhandled API error."
                };
                case URGENT -> new String[]{
                        "Starbucks iOS App crashes immediately upon selecting custom milk options",
                        customerName + " reported critical application crash whenever clicking 'Oatmilk' or 'Almondmilk' customization toggles on version 5.1.0."
                };
            };
            case "Billing & Invoicing" -> switch (priority) {
                case LOW -> new String[]{
                        "Paper receipt request at Drive-thru lane was omitted",
                        customerName + " did not receive a physical tax invoice receipt at the pickup window after purchasing a bag of Pike Place roast beans."
                };
                case MEDIUM -> new String[]{
                        "Double charged for Iced Brown Sugar Oatmilk Shaken Espresso",
                        customerName + " noticed two distinct charges of $6.45 on their credit card statement for a single beverage transaction."
                };
                case HIGH -> new String[]{
                        "Starbucks e-Gift card $50 reload debited from bank but not credited to balance",
                        customerName + " authorized a $50 auto-reload. The bank account confirmed withdrawal, but the Starbucks Rewards app balance remained at $2.15."
                };
                case URGENT -> new String[]{
                        "Duplicate unauthorized charges totaling $148 on corporate Starbucks card",
                        customerName + " detected repeated unauthorized automated reloads within 15 minutes while attempting to purchase office coffee boxes."
                };
            };
            case "Account & Access Security" -> switch (priority) {
                case LOW -> new String[]{
                        "Promotional marketing email unsubscribe link failing to update preferences",
                        customerName + " attempted to opt out of promotional push notifications but continues to receive daily bonus star email announcements."
                };
                case MEDIUM -> new String[]{
                        "Starbucks Rewards physical Gold member card delivery delayed by 4 weeks",
                        customerName + " achieved Gold status last month but has not received their personalized physical membership card via mail."
                };
                case HIGH -> new String[]{
                        "Two-factor authentication SMS code not arriving on verified phone number",
                        customerName + " is unable to access Starbucks Rewards account because the 6-digit one-time passcode SMS fails to deliver."
                };
                case URGENT -> new String[]{
                        "Starbucks Rewards account locked after unrecognized password reset request",
                        customerName + " received an unauthorized password reset email and found their account locked, preventing use of $120 in accumulated stars."
                };
            };
            case "Service Outage / Critical Incident" -> switch (priority) {
                case LOW -> new String[]{
                        "Store locator map loading slowly during weekend afternoon",
                        customerName + " observed that the interactive map feature took over 10 seconds to display drive-thru hours for nearby locations."
                };
                case MEDIUM -> new String[]{
                        "Starbucks Rewards star challenge tracker page displaying 500 error",
                        customerName + " cannot view progress on the 'Order 3 Days in a Row' bonus star challenge due to a persistent server error."
                };
                case HIGH -> new String[]{
                        "Store Point-of-Sale terminal unable to scan mobile member barcodes",
                        customerName + " reported that barcode scanners at the register were completely offline, preventing customers from earning loyalty stars."
                };
                case URGENT -> new String[]{
                        "Regional Mobile Order & Pay service outage during 8:00 AM rush hour",
                        customerName + " and dozens of morning commuters experienced complete service disruption; orders placed were not routed to barista order tickets."
                };
            };
            case "Hardware & Equipment" -> switch (priority) {
                case LOW -> new String[]{
                        "Drive-thru order speaker static causing miscommunication",
                        customerName + " noted that the exterior microphone at the drive-thru lane had heavy interference, requiring repeat orders."
                };
                case MEDIUM -> new String[]{
                        "Digital pickup status display board frozen at store counter",
                        customerName + " observed that the customer-facing order readiness screen was frozen on yesterday's timestamp, causing pickup confusion."
                };
                case HIGH -> new String[]{
                        "Nitro Cold Brew tap dispensing flat beverage with no cascading crema",
                        customerName + " received a cold brew that lacked nitrogen infusion; the barista indicated the nitrogen pressure line was malfunctioning."
                };
                case URGENT -> new String[]{
                        "Mastrena II espresso machine boiler failure halting all espresso beverages",
                        customerName + " experienced cancelled orders as the primary commercial espresso machine shut down due to boiler temperature errors."
                };
            };
            default -> switch (priority) {
                case LOW -> new String[]{
                        "Inquiry regarding dairy-free allergen protocols for seasonal holiday drinks",
                        customerName + " submitted a general question asking if gingerbread and peppermint syrups are manufactured in nut-free facilities."
                };
                case MEDIUM -> new String[]{
                        "Customer feedback on store seating arrangement and lack of laptop power outlets",
                        customerName + " submitted suggestions to improve seating comfort and restore electrical outlets for remote workers at the Broadway location."
                };
                case HIGH -> new String[]{
                        "Inquiry regarding expiring 400 Stars balance while traveling internationally",
                        customerName + " requested an extension on 400 stars set to expire while deployed on a work assignment outside Starbucks operational regions."
                };
                case URGENT -> new String[]{
                        "Severe allergic incident complaint: dairy milk used instead of requested oatmilk",
                        customerName + " filed an urgent report stating their beverage sticker showed oatmilk, but whole milk was accidentally steamed, triggering an allergic reaction."
                };
            };
        };
    }
}
