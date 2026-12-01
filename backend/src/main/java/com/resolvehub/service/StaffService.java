package com.resolvehub.service;

import com.resolvehub.dto.request.CreateStaffRequest;
import com.resolvehub.dto.response.UserResponse;

import java.util.List;
import java.util.UUID;

public interface StaffService {
    List<UserResponse> getAllStaff();
    List<UserResponse> getActiveStaff();
    UserResponse createStaff(CreateStaffRequest request);
    UserResponse toggleStaffStatus(UUID staffId);
}
