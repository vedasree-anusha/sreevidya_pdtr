package com.campusconnect.dto;

public record CollegeProfile (
    Long id,
    String collegeName,
    String tagline,
    String description,
    String address,
    String phone,
    String email,
    String principalName
 ) {}
