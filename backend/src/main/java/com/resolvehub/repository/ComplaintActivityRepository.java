package com.resolvehub.repository;

import com.resolvehub.entity.ComplaintActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ComplaintActivityRepository extends JpaRepository<ComplaintActivity, Long> {
    List<ComplaintActivity> findAllByComplaintIdOrderByCreatedAtAsc(UUID complaintId);
}
