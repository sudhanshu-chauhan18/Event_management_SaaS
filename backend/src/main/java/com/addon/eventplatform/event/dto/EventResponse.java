package com.addon.eventplatform.event.dto;

import com.addon.eventplatform.event.Event;
import com.addon.eventplatform.event.EventMode;
import com.addon.eventplatform.event.EventStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/** Full event detail returned to the owning organization. */
public record EventResponse(
        Long id,
        Long organizationId,
        String name,
        String description,
        String category,
        LocalDate eventDate,
        LocalTime startTime,
        LocalTime endTime,
        EventMode mode,
        String venue,
        String onlineUrl,
        String organizerName,
        String organizerEmail,
        String organizerPhone,
        String contactEmail,
        String contactPhone,
        String bannerUrl,
        String logoUrl,
        String promoVideoUrl,
        EventStatus status,
        String publicSlug,
        Instant publishedAt,
        LocalDate registrationStart,
        LocalDate registrationEnd,
        Integer maxRegistrations,
        Instant createdAt,
        Instant updatedAt
) {
    public static EventResponse from(Event e) {
        return new EventResponse(
                e.getId(),
                e.getOrganization().getId(),
                e.getName(),
                e.getDescription(),
                e.getCategory(),
                e.getEventDate(),
                e.getStartTime(),
                e.getEndTime(),
                e.getMode(),
                e.getVenue(),
                e.getOnlineUrl(),
                e.getOrganizerName(),
                e.getOrganizerEmail(),
                e.getOrganizerPhone(),
                e.getContactEmail(),
                e.getContactPhone(),
                e.getBannerUrl(),
                e.getLogoUrl(),
                e.getPromoVideoUrl(),
                e.getStatus(),
                e.getPublicSlug(),
                e.getPublishedAt(),
                e.getRegistrationStart(),
                e.getRegistrationEnd(),
                e.getMaxRegistrations(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
