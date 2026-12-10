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
import com.addon.eventplatform.ticket.TicketCategoryRepository;
import com.addon.eventplatform.ticket.dto.TicketCategoryResponse;
import com.addon.eventplatform.publicsite.dto.PublicEventResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public PublicEventService(EventRepository eventRepository,
                              LandingPageRepository landingPageRepository,
                              TicketCategoryRepository ticketRepository,
                              FormFieldRepository formFieldRepository) {
        this.eventRepository = eventRepository;
        this.landingPageRepository = landingPageRepository;
        this.ticketRepository = ticketRepository;
        this.formFieldRepository = formFieldRepository;
    }

    @Transactional(readOnly = true)
    public PublicEventResponse getBySlug(String slug) {
        Event event = eventRepository.findByPublicSlug(slug)
                .filter(e -> e.getStatus() == EventStatus.PUBLISHED)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        Long eventId = event.getId();

        LandingPageResponse landing = landingPageRepository.findByEventId(eventId)
                .map(PublicEventService::publicLanding)
                .orElse(null);

        List<TicketCategoryResponse> tickets = ticketRepository
                .findByEventIdOrderBySortOrderAsc(eventId).stream()
                .filter(t -> t.isActive())
                .map(TicketCategoryResponse::from)
                .toList();

        List<FormFieldResponse> fields = formFieldRepository
                .findByEventIdOrderBySortOrderAsc(eventId).stream()
                .map(FormFieldResponse::from)
                .toList();

        return new PublicEventResponse(
                slug, PublicEventResponse.EventInfo.from(event), landing, tickets, fields);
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
