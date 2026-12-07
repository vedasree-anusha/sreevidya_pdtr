package com.campusconnect.auth;

import com.campusconnect.auth.dto.LoginRequest;
import com.campusconnect.user.Role;
import com.campusconnect.user.User;
import com.campusconnect.user.UserRepository;

import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.ApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminInitializerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private Validator validator;

    @Test
    void provisionsAdminWithEncodedPassword() {
        String password = "strong-admin-password";
        String encodedPassword = "bcrypt-hash";
        when(validator.validateValue(LoginRequest.class, "email", "admin@example.com"))
                .thenReturn(Set.of());
        when(userRepository.findByEmail("admin@example.com"))
                .thenReturn(Optional.empty());
        when(userRepository.existsByRole(Role.ADMIN)).thenReturn(false);
        when(passwordEncoder.encode(password)).thenReturn(encodedPassword);

        initializer("admin@example.com", password).run(arguments());

        verify(userRepository).lockRoleForProvisioning(Role.ADMIN);
        verify(userRepository).createUser(
                any(UUID.class),
                eq("admin@example.com"),
                eq(encodedPassword),
                eq(Role.ADMIN)
        );
    }

    @Test
    void doesNotProvisionAnotherAdminWhenConfiguredAdminAlreadyExists() {
        User existingAdmin = new User(
                UUID.randomUUID(),
                "admin@example.com",
                "existing-hash",
                "ACTIVE",
                List.of(Role.ADMIN.name())
        );
        when(userRepository.findByEmail("admin@example.com"))
                .thenReturn(Optional.of(existingAdmin));
        when(validator.validateValue(LoginRequest.class, "email", "admin@example.com"))
                .thenReturn(Set.of());

        initializer("admin@example.com", "strong-admin-password")
                .run(arguments());

        verify(userRepository).lockRoleForProvisioning(Role.ADMIN);
        verify(userRepository, never()).createUser(
                any(UUID.class),
                any(),
                any(),
                any()
        );
    }

    @Test
    void rejectsPartialAdminConfiguration() {
        AdminInitializer initializer =
                initializer("admin@example.com", "");

        assertThrows(
                IllegalStateException.class,
                () -> initializer.run(arguments())
        );

        verifyNoInteractions(userRepository, passwordEncoder);
    }

    private AdminInitializer initializer(String email, String password) {
        return new AdminInitializer(
                userRepository,
                passwordEncoder,
                validator,
                email,
                password
        );
    }

    private ApplicationArguments arguments() {
        return mock(ApplicationArguments.class);
    }
}
