package com.campusconnect.admin.dto;

import java.time.LocalDate;

public record AdminAnnouncement(
        Long id,
        String title,
        String description,
        LocalDate publishedOn,
        boolean active
) {}
