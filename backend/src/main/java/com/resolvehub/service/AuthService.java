package com.resolvehub.service;

import com.resolvehub.dto.request.LoginRequest;
import com.resolvehub.dto.request.RegisterRequest;
import com.resolvehub.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
}
