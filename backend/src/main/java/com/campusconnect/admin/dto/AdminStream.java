package com.campusconnect.admin.dto;

public record AdminStream(
        Long id,
        String name,
        String description,
        Integer displayOrder,
        boolean active
) {}
