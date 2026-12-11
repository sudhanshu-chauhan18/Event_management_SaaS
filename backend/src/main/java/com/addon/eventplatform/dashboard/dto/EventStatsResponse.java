package com.addon.eventplatform.dashboard.dto;

import com.addon.eventplatform.event.EventStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * Per-event analytics for the management dashboard (Module 9): headline totals,
 * a per-ticket breakdown, and a registrations-over-time series for the chart.
 */
public record EventStatsResponse(
        Long eventId,
        String eventName,
        EventStatus status,
        long totalRegistrations,
        Integer maxRegistrations,
        Integer seatsRemaining,
        List<TicketStat> ticketBreakdown,
        List<DailyCount> registrationsByDay
) {
    /** Registrations against one ticket category (or the "no ticket" bucket). */
    public record TicketStat(
            Long ticketCategoryId,
            String name,
            long count,
            Integer capacity
    ) {}

    /** Registrations created on a given calendar day. */
    public record DailyCount(LocalDate date, long count) {}
}
