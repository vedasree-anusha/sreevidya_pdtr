package com.campusconnect.dto;

public record FacultyProfile(
        Long id,
        String fullName,
        String designation,
        String qualification,
        String subjects,
        String biography,
        String photoUrl
) {}
