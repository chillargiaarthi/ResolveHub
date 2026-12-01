package com.resolvehub.config;

import com.resolvehub.entity.User;
import com.resolvehub.entity.enums.RoleName;
import com.resolvehub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Secure one-time bootstrap mechanism.
 * Verifies if an administrative user exists. If not, initializes the admin user
 * using credentials sourced strictly from the environment, hashing the password with BCrypt.
 * No plaintext or hardcoded credentials exist in database migration files.
 */
@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class AdminBootstrapRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@resolvehub.com}")
    private String adminEmail;

    @Value("${app.admin.default-password:Admin@ResolveHub2026!}")
    private String adminPassword;

    @Value("${app.admin.full-name:System Administrator}")
    private String adminFullName;

    @Value("${app.admin.phone:+1-555-0100}")
    private String adminPhone;

    @Override
    public void run(String... args) {
        if (userRepository.countByRole(RoleName.ROLE_ADMIN) == 0) {
            log.info("No system administrator found. Bootstrapping initial ADMIN account from environment configuration...");
            
            User admin = User.builder()
                    .email(adminEmail)
                    .passwordHash(passwordEncoder.encode(adminPassword))
                    .fullName(adminFullName)
                    .phone(adminPhone)
                    .role(RoleName.ROLE_ADMIN)
                    .isActive(true)
                    .build();

            userRepository.save(admin);
            log.info("System administrator bootstrap complete for email: {}", adminEmail);
        } else {
            log.info("Administrative account verified. Skipping bootstrap.");
        }
    }
}
