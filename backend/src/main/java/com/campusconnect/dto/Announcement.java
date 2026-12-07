package com.campusconnect.dto;

import java.time.LocalDate;

public record Announcement(
        Long id,
        String title,
        String description,
        LocalDate publishedOn
) {}
