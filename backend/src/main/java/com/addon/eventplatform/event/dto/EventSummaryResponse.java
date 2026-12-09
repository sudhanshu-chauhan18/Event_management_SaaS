package com.addon.eventplatform.event.dto;

import com.addon.eventplatform.event.Event;
import com.addon.eventplatform.event.EventMode;
import com.addon.eventplatform.event.EventStatus;

import java.time.LocalDate;
import java.time.LocalTime;

/** Compact event row for list/grid views. */
public record EventSummaryResponse(
        Long id,
        String name,
        String category,
        LocalDate eventDate,
        LocalTime startTime,
        EventMode mode,
        String venue,
        EventStatus status,
        String bannerUrl,
        String logoUrl
) {
    public static EventSummaryResponse from(Event e) {
        return new EventSummaryResponse(
                e.getId(),
                e.getName(),
                e.getCategory(),
                e.getEventDate(),
                e.getStartTime(),
                e.getMode(),
                e.getVenue(),
                e.getStatus(),
                e.getBannerUrl(),
                e.getLogoUrl()
        );
    }
}
