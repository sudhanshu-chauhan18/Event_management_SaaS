package com.addon.eventplatform.admin.dto;

import java.time.Instant;

/** One organization row in the admin panel, with its event / registration tallies. */
public record AdminOrgResponse(
        Long id,
        String name,
        String email,
        String phone,
        String role,
        boolean active,
        long eventCount,
        long registrationCount,
        Instant createdAt
) {}
