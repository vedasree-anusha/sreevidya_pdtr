package com.campusconnect.admin.dto;

public record AdminFaculty(
        Long id,
        String fullName,
        String designation,
        String qualification,
        String subjects,
        String biography,
        String photoUrl,
        Integer displayOrder,
        boolean published
) {}
