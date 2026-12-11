package com.addon.eventplatform.publicsite;

import com.addon.eventplatform.common.exception.ResourceNotFoundException;
import com.addon.eventplatform.event.Event;
import com.addon.eventplatform.event.EventRepository;
import com.addon.eventplatform.event.EventStatus;
import com.addon.eventplatform.form.FormFieldRepository;
import com.addon.eventplatform.form.dto.FormFieldResponse;
import com.addon.eventplatform.landing.LandingPage;
import com.addon.eventplatform.landing.LandingPageRepository;
import com.addon.eventplatform.landing.dto.LandingPageResponse;
import com.addon.eventplatform.landing.dto.SectionResponse;
import com.addon.eventplatform.registration.RegistrationRepository;
import com.addon.eventplatform.ticket.TicketCategory;
import com.addon.eventplatform.ticket.TicketCategoryRepository;
import com.addon.eventplatform.ticket.dto.TicketCategoryResponse;
import com.addon.eventplatform.publicsite.dto.PublicEventResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Assembles the public (anonymous) view of an event. Only PUBLISHED events are
 * reachable here — a draft or unpublished event returns 404, so the shareable
 * link is private until the organizer publishes.
 */
@Service
public class PublicEventService {

    private final EventRepository eventRepository;
    private final LandingPageRepository landingPageRepository;
    private final TicketCategoryRepository ticketRepository;
    private final FormFieldRepository formFieldRepository;
    private final RegistrationRepository registrationRepository;

    public PublicEventService(EventRepository eventRepository,
                              LandingPageRepository landingPageRepository,
                              TicketCategoryRepository ticketRepository,
                              FormFieldRepository formFieldRepository,
                              RegistrationRepository registrationRepository) {
        this.eventRepository = eventRepository;
        this.landingPageRepository = landingPageRepository;
        this.ticketRepository = ticketRepository;
        this.formFieldRepository = formFieldRepository;
        this.registrationRepository = registrationRepository;
    }

    @Transactional(readOnly = true)
    public PublicEventResponse getBySlug(String slug) {
        // PUBLISHED and CLOSED events are both publicly viewable; CLOSED just can't register.
        Event event = eventRepository.findByPublicSlug(slug)
                .filter(e -> e.getStatus() == EventStatus.PUBLISHED || e.getStatus() == EventStatus.CLOSED)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        Long eventId = event.getId();

        LandingPageResponse landing = landingPageRepository.findByEventId(eventId)
                .map(PublicEventService::publicLanding)
                .orElse(null);

        List<TicketCategory> activeTickets = ticketRepository
                .findByEventIdOrderBySortOrderAsc(eventId).stream()
                .filter(TicketCategory::isActive)
                .toList();
        List<TicketCategoryResponse> tickets = activeTickets.stream()
                .map(TicketCategoryResponse::from)
                .toList();

        List<FormFieldResponse> fields = formFieldRepository
                .findByEventIdOrderBySortOrderAsc(eventId).stream()
                .map(FormFieldResponse::from)
                .toList();

        // --- registration availability (same gate the register endpoint enforces) ---
        long registered = registrationRepository.countByEventId(eventId);
        Integer seatsRemaining = event.getMaxRegistrations() == null
                ? null : Math.max(0, event.getMaxRegistrations() - (int) registered);
        String message = registrationMessage(event, activeTickets, seatsRemaining);

        return new PublicEventResponse(
                slug, PublicEventResponse.EventInfo.from(event), landing, tickets, fields,
                message == null, message, seatsRemaining);
    }

    /** Returns null when registration is open, otherwise the reason it's closed. */
    private String registrationMessage(Event event, List<TicketCategory> activeTickets, Integer seatsRemaining) {
        if (event.getStatus() == EventStatus.CLOSED) return "Registration is closed for this event";
        LocalDate today = LocalDate.now();
        if (event.getRegistrationStart() != null && today.isBefore(event.getRegistrationStart()))
            return "Registration opens on " + event.getRegistrationStart();
        if (event.getRegistrationEnd() != null && today.isAfter(event.getRegistrationEnd()))
            return "Registration has closed";
        if (seatsRemaining != null && seatsRemaining <= 0) return "This event is full";
        boolean allSoldOut = !activeTickets.isEmpty() && activeTickets.stream().allMatch(TicketCategory::isSoldOut);
        if (allSoldOut) return "All tickets are sold out";
        return null;
    }

    /** Build the landing response but drop hidden sections — the public never sees them. */
    private static LandingPageResponse publicLanding(LandingPage page) {
        LandingPageResponse full = LandingPageResponse.from(page);
        List<SectionResponse> visible = full.sections().stream()
                .filter(SectionResponse::enabled)
                .toList();
        return new LandingPageResponse(
                full.id(), full.eventId(), full.template(),
                full.primaryColor(), full.secondaryColor(), full.backgroundColor(),
                full.textColor(), full.fontFamily(), full.heroHeading(), full.heroSubheading(),
                visible);
    }
}
