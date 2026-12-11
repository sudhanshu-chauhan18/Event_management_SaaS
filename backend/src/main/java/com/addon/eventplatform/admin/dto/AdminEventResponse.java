package com.addon.eventplatform.admin.dto;

import com.addon.eventplatform.event.EventMode;
import com.addon.eventplatform.event.EventStatus;

import java.time.Instant;
import java.time.LocalDate;

/** One event row in the admin panel, across all organizations. */
public record AdminEventResponse(
        Long id,
        String name,
        Long organizationId,
        String organizationName,
        EventStatus status,
        EventMode mode,
        LocalDate eventDate,
        String publicSlug,
        long registrationCount,
        Instant createdAt
) {}
