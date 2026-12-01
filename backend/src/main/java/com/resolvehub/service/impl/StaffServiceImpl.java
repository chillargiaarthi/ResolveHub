package com.resolvehub.service.impl;

import com.resolvehub.dto.request.CreateStaffRequest;
import com.resolvehub.dto.response.UserResponse;
import com.resolvehub.entity.User;
import com.resolvehub.entity.enums.RoleName;
import com.resolvehub.exception.BadRequestException;
import com.resolvehub.exception.ResourceNotFoundException;
import com.resolvehub.repository.UserRepository;
import com.resolvehub.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StaffServiceImpl implements StaffService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllStaff() {
        return userRepository.findAllByRole(RoleName.ROLE_SUPPORT_STAFF).stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getActiveStaff() {
        return userRepository.findAllByRoleAndIsActiveTrue(RoleName.ROLE_SUPPORT_STAFF).stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public UserResponse createStaff(CreateStaffRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("An account with this email already exists");
        }

        User staff = User.builder()
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .phone(request.getPhone() != null ? request.getPhone().trim() : null)
                .role(RoleName.ROLE_SUPPORT_STAFF)
                .isActive(true)
                .build();

        return UserResponse.fromEntity(userRepository.save(staff));
    }

    @Override
    @Transactional
    public UserResponse toggleStaffStatus(UUID staffId) {
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff member not found with id: " + staffId));

        if (staff.getRole() != RoleName.ROLE_SUPPORT_STAFF) {
            throw new BadRequestException("User is not a support staff member");
        }

        staff.setIsActive(!staff.getIsActive());
        return UserResponse.fromEntity(userRepository.save(staff));
    }
}
