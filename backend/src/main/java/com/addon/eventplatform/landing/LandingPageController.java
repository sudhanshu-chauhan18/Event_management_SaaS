package com.addon.eventplatform.landing;

import com.addon.eventplatform.landing.dto.LandingPageResponse;
import com.addon.eventplatform.landing.dto.LandingSettingsRequest;
import com.addon.eventplatform.landing.dto.ReorderRequest;
import com.addon.eventplatform.landing.dto.SectionRequest;
import com.addon.eventplatform.security.OrgPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * Landing-page builder endpoints, nested under an event. Everything is scoped to
 * the authenticated org via the event-ownership check inside the service.
 */
@RestController
@RequestMapping("/api/events/{eventId}/landing")
public class LandingPageController {

    private final LandingPageService service;

    public LandingPageController(LandingPageService service) {
        this.service = service;
    }

    /** Get (or lazily create) the builder page with default sections. */
    @GetMapping
    public LandingPageResponse get(@AuthenticationPrincipal OrgPrincipal me,
                                   @PathVariable Long eventId) {
        return service.getOrCreate(me.getId(), eventId);
    }

    @PutMapping("/settings")
    public LandingPageResponse updateSettings(@AuthenticationPrincipal OrgPrincipal me,
                                              @PathVariable Long eventId,
                                              @Valid @RequestBody LandingSettingsRequest req) {
        return service.updateSettings(me.getId(), eventId, req);
    }

    @PostMapping("/sections")
    public LandingPageResponse addSection(@AuthenticationPrincipal OrgPrincipal me,
                                          @PathVariable Long eventId,
                                          @Valid @RequestBody SectionRequest req) {
        return service.addSection(me.getId(), eventId, req);
    }

    @PutMapping("/sections/{sectionId}")
    public LandingPageResponse updateSection(@AuthenticationPrincipal OrgPrincipal me,
                                             @PathVariable Long eventId,
                                             @PathVariable Long sectionId,
                                             @Valid @RequestBody SectionRequest req) {
        return service.updateSection(me.getId(), eventId, sectionId, req);
    }

    @DeleteMapping("/sections/{sectionId}")
    public LandingPageResponse deleteSection(@AuthenticationPrincipal OrgPrincipal me,
                                             @PathVariable Long eventId,
                                             @PathVariable Long sectionId) {
        return service.deleteSection(me.getId(), eventId, sectionId);
    }

    @PutMapping("/sections/reorder")
    public LandingPageResponse reorder(@AuthenticationPrincipal OrgPrincipal me,
                                       @PathVariable Long eventId,
                                       @Valid @RequestBody ReorderRequest req) {
        return service.reorder(me.getId(), eventId, req);
    }

    @PostMapping("/images")
    public Map<String, String> uploadImage(@AuthenticationPrincipal OrgPrincipal me,
                                           @PathVariable Long eventId,
                                           @RequestParam("file") MultipartFile file) {
        return Map.of("url", service.uploadImage(me.getId(), eventId, file));
    }
}
