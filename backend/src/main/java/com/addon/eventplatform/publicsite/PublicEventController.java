package com.addon.eventplatform.publicsite;

import com.addon.eventplatform.publicsite.dto.PublicEventResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Anonymous public endpoint (no auth — permitted via {@code /api/public/**} in
 * SecurityConfig). Serves the published landing page + registration form by slug.
 */
@RestController
@RequestMapping("/api/public/events")
public class PublicEventController {

    private final PublicEventService service;

    public PublicEventController(PublicEventService service) {
        this.service = service;
    }

    @GetMapping("/{slug}")
    public PublicEventResponse get(@PathVariable String slug) {
        return service.getBySlug(slug);
    }
}
