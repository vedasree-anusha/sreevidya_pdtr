package com.campusconnect.messaging;

import java.time.Instant;
import java.util.UUID;

public record AdmissionEvent(
    UUID eventId,
    String eventType,
    int eventVersion,
    Instant occurredAt,
    UUID enquiryId,
    String applicantName
) {}
