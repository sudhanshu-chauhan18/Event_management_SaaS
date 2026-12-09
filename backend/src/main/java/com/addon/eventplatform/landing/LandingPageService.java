package com.addon.eventplatform.landing;

import com.addon.eventplatform.common.exception.BadRequestException;
import com.addon.eventplatform.common.exception.ResourceNotFoundException;
import com.addon.eventplatform.event.Event;
import com.addon.eventplatform.event.EventService;
import com.addon.eventplatform.landing.dto.LandingPageResponse;
import com.addon.eventplatform.landing.dto.LandingSettingsRequest;
import com.addon.eventplatform.landing.dto.ReorderRequest;
import com.addon.eventplatform.landing.dto.SectionRequest;
import com.addon.eventplatform.storage.StorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * The landing-page builder's logic. All operations go through the owning event
 * (verified via EventService), so a landing page can only be edited by the org
 * that owns the event.
 *
 * When an event's landing page is first opened, a default page is created with
 * the standard sections pre-seeded — giving organizers a ready template to edit
 * ("at least one layout/template").
 */
@Service
public class LandingPageService {

    private static final Map<SectionType, String> DEFAULT_TITLES = Map.of(
            SectionType.ABOUT, "About the Event",
            SectionType.SCHEDULE, "Event Schedule",
            SectionType.SPEAKERS, "Speakers / Guests",
            SectionType.SPONSORS, "Sponsors",
            SectionType.VENUE, "Venue Details",
            SectionType.FAQS, "FAQs",
            SectionType.CONTACT, "Contact Information"
    );

    // The order default sections are seeded in.
    private static final List<SectionType> DEFAULT_ORDER = List.of(
            SectionType.ABOUT, SectionType.SCHEDULE, SectionType.SPEAKERS,
            SectionType.SPONSORS, SectionType.VENUE, SectionType.FAQS, SectionType.CONTACT
    );

    private final LandingPageRepository landingPageRepository;
    private final LandingSectionRepository sectionRepository;
    private final EventService eventService;
    private final StorageService storageService;

    public LandingPageService(LandingPageRepository landingPageRepository,
                              LandingSectionRepository sectionRepository,
                              EventService eventService,
                              StorageService storageService) {
        this.landingPageRepository = landingPageRepository;
        this.sectionRepository = sectionRepository;
        this.eventService = eventService;
        this.storageService = storageService;
    }

    /** Get the builder page, creating a default one (with seeded sections) if needed. */
    @Transactional
    public LandingPageResponse getOrCreate(Long orgId, Long eventId) {
        Event event = eventService.getOwned(orgId, eventId); // 404 if not owned
        LandingPage page = landingPageRepository.findByEventId(eventId)
                .orElseGet(() -> createDefault(event));
        return LandingPageResponse.from(page);
    }

    private LandingPage createDefault(Event event) {
        LandingPage page = new LandingPage();
        page.setEvent(event);
        page.setHeroHeading(event.getName());
        page.setHeroSubheading(event.getCategory());
        int order = 0;
        for (SectionType type : DEFAULT_ORDER) {
            page.addSection(new LandingSection(type, DEFAULT_TITLES.get(type), order++));
        }
        return landingPageRepository.save(page);
    }

    @Transactional
    public LandingPageResponse updateSettings(Long orgId, Long eventId, LandingSettingsRequest req) {
        LandingPage page = ownedPage(orgId, eventId);
        page.setTemplate(req.template());
        if (req.primaryColor() != null) page.setPrimaryColor(req.primaryColor());
        if (req.secondaryColor() != null) page.setSecondaryColor(req.secondaryColor());
        if (req.backgroundColor() != null) page.setBackgroundColor(req.backgroundColor());
        if (req.textColor() != null) page.setTextColor(req.textColor());
        if (req.fontFamily() != null) page.setFontFamily(req.fontFamily());
        page.setHeroHeading(req.heroHeading());
        page.setHeroSubheading(req.heroSubheading());
        return LandingPageResponse.from(landingPageRepository.save(page));
    }

    @Transactional
    public LandingPageResponse addSection(Long orgId, Long eventId, SectionRequest req) {
        LandingPage page = ownedPage(orgId, eventId);
        int nextOrder = page.getSections().stream()
                .mapToInt(LandingSection::getSortOrder).max().orElse(-1) + 1;
        LandingSection section = new LandingSection(req.sectionType(),
                req.title() != null ? req.title() : defaultTitle(req.sectionType()), nextOrder);
        section.setEnabled(req.enabled() == null || req.enabled());
        section.setContent(req.content());
        page.addSection(section);
        landingPageRepository.save(page);
        return LandingPageResponse.from(page);
    }

    @Transactional
    public LandingPageResponse updateSection(Long orgId, Long eventId, Long sectionId, SectionRequest req) {
        LandingPage page = ownedPage(orgId, eventId);
        LandingSection section = sectionRepository.findByIdAndLandingPageId(sectionId, page.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        if (req.title() != null) section.setTitle(req.title());
        if (req.enabled() != null) section.setEnabled(req.enabled());
        section.setContent(req.content());
        sectionRepository.save(section);
        return getOrCreate(orgId, eventId);
    }

    @Transactional
    public LandingPageResponse deleteSection(Long orgId, Long eventId, Long sectionId) {
        LandingPage page = ownedPage(orgId, eventId);
        LandingSection section = sectionRepository.findByIdAndLandingPageId(sectionId, page.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        page.getSections().remove(section);     // orphanRemoval deletes the row
        landingPageRepository.save(page);
        return LandingPageResponse.from(page);
    }

    /** Apply a new order given a full list of this page's section ids. */
    @Transactional
    public LandingPageResponse reorder(Long orgId, Long eventId, ReorderRequest req) {
        LandingPage page = ownedPage(orgId, eventId);
        List<Long> ids = req.sectionIds();
        if (ids.size() != page.getSections().size()) {
            throw new BadRequestException("Reorder must include every section exactly once");
        }
        Map<Long, LandingSection> byId = page.getSections().stream()
                .collect(java.util.stream.Collectors.toMap(LandingSection::getId, s -> s));
        for (int i = 0; i < ids.size(); i++) {
            LandingSection s = byId.get(ids.get(i));
            if (s == null) throw new BadRequestException("Unknown section id: " + ids.get(i));
            s.setSortOrder(i);
        }
        landingPageRepository.save(page);
        return getOrCreate(orgId, eventId);
    }

    @Transactional
    public String uploadImage(Long orgId, Long eventId, MultipartFile file) {
        eventService.getOwned(orgId, eventId); // ownership check
        return storageService.storeImage(file, "landing-images");
    }

    // ----- helpers -----

    private LandingPage ownedPage(Long orgId, Long eventId) {
        eventService.getOwned(orgId, eventId); // 404 if the event isn't this org's
        return landingPageRepository.findByEventId(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Landing page not found"));
    }

    private String defaultTitle(SectionType type) {
        return DEFAULT_TITLES.getOrDefault(type, type.name());
    }
}
