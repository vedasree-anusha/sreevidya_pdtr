package com.campusconnect.admin.dto;

import com.campusconnect.dto.CollegeProfile;

import java.util.List;

public record AdminContentResponse(
        CollegeProfile college,
        List<AdminFaculty> faculty,
        List<AdminStream> streams,
        List<AdminAnnouncement> announcements
) {}
