package com.resolvehub.service;

import com.resolvehub.dto.request.LoginRequest;
import com.resolvehub.dto.request.RegisterRequest;
import com.resolvehub.dto.response.AuthResponse;
import com.resolvehub.entity.User;
import com.resolvehub.entity.enums.RoleName;
import com.resolvehub.exception.BadRequestException;
import com.resolvehub.repository.UserRepository;
import com.resolvehub.security.JwtTokenProvider;
import com.resolvehub.security.UserPrincipal;
import com.resolvehub.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    @InjectMocks
    private AuthServiceImpl authService;

    private User sampleCustomer;
    private UserPrincipal samplePrincipal;
    private Authentication sampleAuth;

    @BeforeEach
    void setUp() {
        sampleCustomer = User.builder()
                .id(UUID.randomUUID())
                .email("john@example.com")
                .passwordHash("hashedSecret")
                .fullName("John Doe")
                .role(RoleName.ROLE_CUSTOMER)
                .isActive(true)
                .build();

        samplePrincipal = new UserPrincipal(
                sampleCustomer.getId(),
                sampleCustomer.getEmail(),
                sampleCustomer.getPasswordHash(),
                sampleCustomer.getFullName(),
                sampleCustomer.getRole(),
                true,
                Collections.emptyList()
        );

        sampleAuth = new UsernamePasswordAuthenticationToken(samplePrincipal, null, samplePrincipal.getAuthorities());
    }

    @Test
    void testRegister_Success_EnforcesRoleCustomer() {
        RegisterRequest request = RegisterRequest.builder()
                .email("john@example.com")
                .password("Password123!")
                .fullName("John Doe")
                .phone("+1234567890")
                .build();

        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("hashedSecret");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(sampleCustomer.getId());
            return u;
        });
        when(authenticationManager.authenticate(any())).thenReturn(sampleAuth);
        when(tokenProvider.generateToken(any())).thenReturn("mocked.jwt.token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("mocked.jwt.token", response.getToken());
        assertEquals(RoleName.ROLE_CUSTOMER, response.getRole());
        assertEquals("john@example.com", response.getEmail());

        verify(userRepository).save(argThat(user -> user.getRole() == RoleName.ROLE_CUSTOMER));
    }

    @Test
    void testRegister_DuplicateEmail_ThrowsBadRequestException() {
        RegisterRequest request = RegisterRequest.builder()
                .email("john@example.com")
                .password("Password123!")
                .fullName("John Doe")
                .build();

        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void testLogin_Success() {
        LoginRequest request = LoginRequest.builder()
                .email("john@example.com")
                .password("Password123!")
                .build();

        when(authenticationManager.authenticate(any())).thenReturn(sampleAuth);
        when(tokenProvider.generateToken(any())).thenReturn("mocked.jwt.token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mocked.jwt.token", response.getToken());
        assertEquals("john@example.com", response.getEmail());
    }
}
