package com.addon.eventplatform.publicsite.dto;

import com.addon.eventplatform.event.Event;
import com.addon.eventplatform.event.EventMode;
import com.addon.eventplatform.form.dto.FormFieldResponse;
import com.addon.eventplatform.landing.dto.LandingPageResponse;
import com.addon.eventplatform.ticket.dto.TicketCategoryResponse;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Everything the anonymous public page needs in one payload: public-safe event
 * details, the landing page (enabled sections only), active ticket categories,
 * and the registration form fields. Owner-only fields (internal ids, status,
 * audit timestamps) are deliberately omitted.
 */
public record PublicEventResponse(
        String slug,
        EventInfo event,
        LandingPageResponse landing,
        List<TicketCategoryResponse> tickets,
        List<FormFieldResponse> formFields,
        boolean registrationOpen,
        String registrationMessage,
        Integer seatsRemaining
) {
    /** Public-facing subset of an event (no org id, no status, no timestamps). */
    public record EventInfo(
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
            String contactEmail,
            String contactPhone,
            String bannerUrl,
            String logoUrl,
            String promoVideoUrl
    ) {
        public static EventInfo from(Event e) {
            return new EventInfo(
                    e.getName(), e.getDescription(), e.getCategory(),
                    e.getEventDate(), e.getStartTime(), e.getEndTime(), e.getMode(),
                    e.getVenue(), e.getOnlineUrl(), e.getOrganizerName(),
                    e.getContactEmail(), e.getContactPhone(),
                    e.getBannerUrl(), e.getLogoUrl(), e.getPromoVideoUrl());
        }
    }
}
