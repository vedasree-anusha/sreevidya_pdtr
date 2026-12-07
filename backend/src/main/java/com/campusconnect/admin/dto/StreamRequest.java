package com.campusconnect.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StreamRequest(
        @NotBlank @Size(max = 100) String name,
        String description,
        @NotNull Integer displayOrder,
        boolean active
) {}
