package com.campusconnect.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CollegeProfileRequest(
        @NotBlank @Size(max = 200) String collegeName,
        @Size(max = 300) String tagline,
        String description,
        String address,
        @Size(max = 30) String phone,
        @Email @Size(max = 150) String email,
        @Size(max = 150) String principalName
) {}
