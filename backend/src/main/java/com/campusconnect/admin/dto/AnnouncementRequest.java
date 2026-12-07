package com.campusconnect.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AnnouncementRequest(
        @NotBlank @Size(max = 250) String title,
        String description,
        @NotNull LocalDate publishedOn,
        boolean active
) {}
