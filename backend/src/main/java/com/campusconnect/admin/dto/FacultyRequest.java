package com.campusconnect.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FacultyRequest(
        @NotBlank @Size(max = 150) String fullName,
        @Size(max = 100) String designation,
        @Size(max = 200) String qualification,
        String subjects,
        String biography,
        String photoUrl,
        @NotNull Integer displayOrder,
        boolean published
) {}
