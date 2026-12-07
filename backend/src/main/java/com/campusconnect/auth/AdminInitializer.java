package com.campusconnect.auth;

import com.campusconnect.auth.dto.LoginRequest;
import com.campusconnect.user.Role;
import com.campusconnect.user.User;
import com.campusconnect.user.UserRepository;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminInitializer.class);
    private static final int MIN_PASSWORD_LENGTH = 12;
    private static final int MAX_BCRYPT_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Validator validator;
    private final String adminEmail;
    private final String adminPassword;

    public AdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            Validator validator,
            @Value("${ADMIN_EMAIL:}") String adminEmail,
            @Value("${ADMIN_PASSWORD:}") String adminPassword
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        boolean hasEmail = StringUtils.hasText(adminEmail);
        boolean hasPassword = StringUtils.hasText(adminPassword);

        if (!hasEmail && !hasPassword) {
            logger.info("Initial admin provisioning is not configured; skipping.");
            return;
        }

        if (!hasEmail || !hasPassword) {
            throw new IllegalStateException(
                    "Set both ADMIN_EMAIL and ADMIN_PASSWORD to provision the initial admin."
            );
        }

        String normalizedEmail = adminEmail.trim();
        validateEmail(normalizedEmail);
        validatePassword(adminPassword);

        userRepository.lockRoleForProvisioning(Role.ADMIN);

        User existingUser = userRepository.findByEmail(normalizedEmail)
                .orElse(null);

        if (existingUser != null) {
            if (existingUser.getRoles().contains(Role.ADMIN.name())) {
                logger.info("Configured admin account is already provisioned; skipping.");
                return;
            }

            throw new IllegalStateException(
                    "ADMIN_EMAIL belongs to an existing non-admin user; refusing to grant admin access."
            );
        }

        if (userRepository.existsByRole(Role.ADMIN)) {
            throw new IllegalStateException(
                    "An admin account already exists; refusing to provision a second admin."
            );
        }

        userRepository.createUser(
                UUID.randomUUID(),
                normalizedEmail,
                passwordEncoder.encode(adminPassword),
                Role.ADMIN
        );

        logger.info("Initial admin account provisioned.");
    }

    private void validateEmail(String email) {
        Set<ConstraintViolation<LoginRequest>> violations =
                validator.validateValue(LoginRequest.class, "email", email);

        if (!violations.isEmpty()) {
            throw new IllegalStateException(
                    "ADMIN_EMAIL must be a valid email address."
            );
        }
    }

    private void validatePassword(String password) {
        int passwordBytes = password.getBytes(StandardCharsets.UTF_8).length;

        if (password.length() < MIN_PASSWORD_LENGTH
                || passwordBytes > MAX_BCRYPT_PASSWORD_BYTES) {
            throw new IllegalStateException(
                    "ADMIN_PASSWORD must be at least 12 characters and no more than 72 UTF-8 bytes."
            );
        }
    }
}
