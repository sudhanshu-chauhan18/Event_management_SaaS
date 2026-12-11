package com.addon.eventplatform.event;

import com.addon.eventplatform.common.exception.ResourceNotFoundException;
import com.addon.eventplatform.event.dto.EventRequest;
import com.addon.eventplatform.event.dto.EventResponse;
import com.addon.eventplatform.event.dto.EventSummaryResponse;
import com.addon.eventplatform.organization.Organization;
import com.addon.eventplatform.organization.OrganizationRepository;
import com.addon.eventplatform.storage.StorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

/**
 * Event CRUD. EVERY method is scoped to the authenticated organization's id, so
 * one org can never read or mutate another org's events — this is the server-side
 * access control the brief requires, enforced at the data layer.
 */
@Service
public class EventService {

    private final EventRepository eventRepository;
    private final OrganizationRepository organizationRepository;
    private final StorageService storageService;

    public EventService(EventRepository eventRepository,
                        OrganizationRepository organizationRepository,
                        StorageService storageService) {
        this.eventRepository = eventRepository;
        this.organizationRepository = organizationRepository;
        this.storageService = storageService;
    }

    @Transactional
    public EventResponse create(Long orgId, EventRequest req) {
        Organization owner = organizationRepository.getReferenceById(orgId);
        Event event = new Event();
        event.setOrganization(owner);
        apply(event, req);
        return EventResponse.from(eventRepository.save(event));
    }

    @Transactional(readOnly = true)
    public List<EventSummaryResponse> list(Long orgId) {
        return eventRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId)
                .stream().map(EventSummaryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public EventResponse get(Long orgId, Long eventId) {
        return EventResponse.from(getOwned(orgId, eventId));
    }

    @Transactional
    public EventResponse update(Long orgId, Long eventId, EventRequest req) {
        Event event = getOwned(orgId, eventId);
        apply(event, req);
        return EventResponse.from(eventRepository.save(event));
    }

    /**
     * Publish an event: assign a shareable public slug on first publish and flip
     * the status to PUBLISHED. Re-publishing reuses the same slug (so a shared link
     * keeps working). Requires a name, which every event has.
     */
    @Transactional
    public EventResponse publish(Long orgId, Long eventId) {
        Event event = getOwned(orgId, eventId);
        if (event.getPublicSlug() == null) {
            event.setPublicSlug(generateUniqueSlug(event.getName()));
        }
        if (event.getPublishedAt() == null) {
            event.setPublishedAt(Instant.now());
        }
        event.setStatus(EventStatus.PUBLISHED);
        return EventResponse.from(eventRepository.save(event));
    }

    /** Take a published event offline. The public link stops working but the slug is kept. */
    @Transactional
    public EventResponse unpublish(Long orgId, Long eventId) {
        Event event = getOwned(orgId, eventId);
        event.setStatus(EventStatus.DRAFT);
        return EventResponse.from(eventRepository.save(event));
    }

    /**
     * Close registrations: the public page stays visible but no new sign-ups are
     * accepted. Only meaningful for a published event.
     */
    @Transactional
    public EventResponse closeRegistrations(Long orgId, Long eventId) {
        Event event = getOwned(orgId, eventId);
        event.setStatus(EventStatus.CLOSED);
        return EventResponse.from(eventRepository.save(event));
    }

    /** Re-open a closed event's registrations. */
    @Transactional
    public EventResponse reopenRegistrations(Long orgId, Long eventId) {
        Event event = getOwned(orgId, eventId);
        if (event.getPublicSlug() == null) {
            event.setPublicSlug(generateUniqueSlug(event.getName()));
        }
        event.setStatus(EventStatus.PUBLISHED);
        return EventResponse.from(eventRepository.save(event));
    }

    @Transactional
    public void delete(Long orgId, Long eventId) {
        Event event = getOwned(orgId, eventId);
        // Best-effort cleanup of stored media before removing the row.
        storageService.delete(event.getBannerUrl());
        storageService.delete(event.getLogoUrl());
        eventRepository.delete(event);
    }

    @Transactional
    public String uploadBanner(Long orgId, Long eventId, MultipartFile file) {
        Event event = getOwned(orgId, eventId);
        storageService.delete(event.getBannerUrl());
        String url = storageService.storeImage(file, "event-banners");
        event.setBannerUrl(url);
        eventRepository.save(event);
        return url;
    }

    @Transactional
    public String uploadLogo(Long orgId, Long eventId, MultipartFile file) {
        Event event = getOwned(orgId, eventId);
        storageService.delete(event.getLogoUrl());
        String url = storageService.storeImage(file, "event-logos");
        event.setLogoUrl(url);
        eventRepository.save(event);
        return url;
    }

    /**
     * Fetch an event only if it belongs to this org. Returns 404 for both
     * "doesn't exist" and "belongs to someone else" so we never leak existence.
     */
    @Transactional(readOnly = true)
    public Event getOwned(Long orgId, Long eventId) {
        return eventRepository.findByIdAndOrganizationId(eventId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
    }

    /** Build "my-event-name-<random>" and retry the suffix until it's unique. */
    private String generateUniqueSlug(String name) {
        String base = name == null ? "event" : name.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (base.isBlank()) base = "event";
        if (base.length() > 60) base = base.substring(0, 60);
        for (int i = 0; i < 20; i++) {
            String suffix = Long.toString(Math.abs(java.util.UUID.randomUUID().getMostSignificantBits()), 36);
            String candidate = base + "-" + suffix.substring(0, Math.min(6, suffix.length()));
            if (!eventRepository.existsByPublicSlug(candidate)) {
                return candidate;
            }
        }
        // Extremely unlikely fallback: fully random slug.
        return "event-" + java.util.UUID.randomUUID().toString().substring(0, 12);
    }

    private void apply(Event e, EventRequest req) {
        e.setName(req.name().trim());
        e.setDescription(req.description());
        e.setCategory(req.category());
        e.setEventDate(req.eventDate());
        e.setStartTime(req.startTime());
        e.setEndTime(req.endTime());
        e.setMode(req.mode());
        e.setVenue(req.venue());
        e.setOnlineUrl(req.onlineUrl());
        e.setOrganizerName(req.organizerName());
        e.setOrganizerEmail(req.organizerEmail());
        e.setOrganizerPhone(req.organizerPhone());
        e.setContactEmail(req.contactEmail());
        e.setContactPhone(req.contactPhone());
        e.setPromoVideoUrl(req.promoVideoUrl());
        e.setRegistrationStart(req.registrationStart());
        e.setRegistrationEnd(req.registrationEnd());
        e.setMaxRegistrations(req.maxRegistrations());
    }
}
