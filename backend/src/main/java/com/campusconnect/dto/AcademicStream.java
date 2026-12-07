package com.campusconnect.dto;

public record AcademicStream (
    Long id,
    String name,
    String description,
    Integer displayOrder
) { }
