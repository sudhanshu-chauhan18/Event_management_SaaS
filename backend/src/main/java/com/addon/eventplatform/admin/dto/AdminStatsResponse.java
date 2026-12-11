package com.addon.eventplatform.admin.dto;

/** Platform-wide headline counters for the admin panel (Module 10). */
public record AdminStatsResponse(
        long totalOrganizations,
        long activeOrganizations,
        long totalEvents,
        long publishedEvents,
        long takenDownEvents,
        long totalRegistrations
) {}
