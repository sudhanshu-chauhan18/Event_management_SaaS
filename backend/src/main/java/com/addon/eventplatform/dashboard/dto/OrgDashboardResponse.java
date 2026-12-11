package com.addon.eventplatform.dashboard.dto;

import com.addon.eventplatform.event.dto.EventSummaryResponse;

import java.time.Instant;
import java.util.List;

/**
 * Organization-wide dashboard (Module 2): headline counters across all of the
 * org's events, the next upcoming events, a per-event registration tally for the
 * chart, and a recent-registrations activity feed.
 */
public record OrgDashboardResponse(
        long totalEvents,
        long publishedEvents,
        long draftEvents,
        long closedEvents,
        long totalRegistrations,
        List<EventSummaryResponse> upcomingEvents,
        List<EventRegCount> registrationsByEvent,
        List<RecentRegistration> recentRegistrations
) {
    /** Registration tally for one event, for the dashboard bar chart. */
    public record EventRegCount(Long eventId, String eventName, long count) {}

    /** A single recent registration for the activity feed. */
    public record RecentRegistration(
            String registrationCode,
            String participantName,
            String eventName,
            Instant createdAt
    ) {}
}
