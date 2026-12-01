package com.resolvehub.repository;

import com.resolvehub.entity.User;
import com.resolvehub.entity.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findAllByRole(RoleName role);
    List<User> findAllByRoleAndIsActiveTrue(RoleName role);
    long countByRole(RoleName role);
    long countByRoleAndIsActiveTrue(RoleName role);
}
