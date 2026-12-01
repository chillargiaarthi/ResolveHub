package com.resolvehub.repository;

import com.resolvehub.entity.Complaint;
import com.resolvehub.entity.enums.ComplaintStatus;
import com.resolvehub.entity.enums.Priority;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, UUID> {

    @Query(value = "SELECT generate_ticket_number()", nativeQuery = true)
    String generateTicketNumber();

    Optional<Complaint> findByTicketNumber(String ticketNumber);

    List<Complaint> findAllByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    List<Complaint> findAllByAssignedStaffIdOrderByCreatedAtDesc(UUID staffId);

    List<Complaint> findAllByAssignedStaffIdAndStatusOrderByCreatedAtDesc(UUID staffId, ComplaintStatus status);

    @Query("SELECT c FROM Complaint c WHERE " +
           "(:status IS NULL OR c.status = :status) AND " +
           "(:priority IS NULL OR c.priority = :priority) AND " +
           "(:categoryId IS NULL OR c.category.id = :categoryId) AND " +
           "(:staffId IS NULL OR (c.assignedStaff IS NOT NULL AND c.assignedStaff.id = :staffId)) AND " +
           "(:search IS NULL OR LOWER(c.ticketNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY c.createdAt DESC")
    Page<Complaint> findWithFilters(@Param("status") ComplaintStatus status,
                                    @Param("priority") Priority priority,
                                    @Param("categoryId") Long categoryId,
                                    @Param("staffId") UUID staffId,
                                    @Param("search") String search,
                                    Pageable pageable);

    long countByStatus(ComplaintStatus status);

    @Query("SELECT COUNT(c) FROM Complaint c WHERE c.status NOT IN ('RESOLVED', 'CLOSED', 'REJECTED') AND c.slaDueAt < :now")
    long countOverdueComplaints(@Param("now") OffsetDateTime now);

    @Query("SELECT COUNT(c) FROM Complaint c WHERE c.status IN ('RESOLVED', 'CLOSED') AND c.resolvedAt <= c.slaDueAt")
    long countMetSlaComplaints();

    @Query("SELECT COUNT(c) FROM Complaint c WHERE c.status IN ('RESOLVED', 'CLOSED') AND c.resolvedAt > c.slaDueAt")
    long countResolvedLateComplaints();

    @Query("SELECT c FROM Complaint c WHERE c.status NOT IN ('RESOLVED', 'CLOSED', 'REJECTED') AND c.slaDueAt < :now")
    List<Complaint> findActiveOverdueComplaints(@Param("now") OffsetDateTime now);

    @Query("SELECT c.category.name, COUNT(c) FROM Complaint c GROUP BY c.category.name")
    List<Object[]> countComplaintsByCategory();

    @Query("SELECT c.status, COUNT(c) FROM Complaint c GROUP BY c.status")
    List<Object[]> countComplaintsByStatusGroup();
}
