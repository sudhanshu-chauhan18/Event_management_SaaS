package com.addon.eventplatform.event;

import com.addon.eventplatform.event.dto.EventRequest;
import com.addon.eventplatform.event.dto.EventResponse;
import com.addon.eventplatform.event.dto.EventSummaryResponse;
import com.addon.eventplatform.security.OrgPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * Event management for the authenticated organization. The current org is taken
 * from the JWT principal (never from the request body), so clients cannot act on
 * behalf of another org.
 */
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<EventSummaryResponse> list(@AuthenticationPrincipal OrgPrincipal me) {
        return eventService.list(me.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse create(@AuthenticationPrincipal OrgPrincipal me,
                                @Valid @RequestBody EventRequest req) {
        return eventService.create(me.getId(), req);
    }

    @GetMapping("/{id}")
    public EventResponse get(@AuthenticationPrincipal OrgPrincipal me, @PathVariable Long id) {
        return eventService.get(me.getId(), id);
    }

    @PutMapping("/{id}")
    public EventResponse update(@AuthenticationPrincipal OrgPrincipal me,
                                @PathVariable Long id,
                                @Valid @RequestBody EventRequest req) {
        return eventService.update(me.getId(), id, req);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@AuthenticationPrincipal OrgPrincipal me, @PathVariable Long id) {
        eventService.delete(me.getId(), id);
        return Map.of("message", "Event deleted");
    }

    @PostMapping("/{id}/publish")
    public EventResponse publish(@AuthenticationPrincipal OrgPrincipal me, @PathVariable Long id) {
        return eventService.publish(me.getId(), id);
    }

    @PostMapping("/{id}/unpublish")
    public EventResponse unpublish(@AuthenticationPrincipal OrgPrincipal me, @PathVariable Long id) {
        return eventService.unpublish(me.getId(), id);
    }

    @PostMapping("/{id}/close")
    public EventResponse closeRegistrations(@AuthenticationPrincipal OrgPrincipal me, @PathVariable Long id) {
        return eventService.closeRegistrations(me.getId(), id);
    }

    @PostMapping("/{id}/reopen")
    public EventResponse reopenRegistrations(@AuthenticationPrincipal OrgPrincipal me, @PathVariable Long id) {
        return eventService.reopenRegistrations(me.getId(), id);
    }

    @PostMapping("/{id}/banner")
    public Map<String, String> uploadBanner(@AuthenticationPrincipal OrgPrincipal me,
                                            @PathVariable Long id,
                                            @RequestParam("file") MultipartFile file) {
        return Map.of("bannerUrl", eventService.uploadBanner(me.getId(), id, file));
    }

    @PostMapping("/{id}/logo")
    public Map<String, String> uploadLogo(@AuthenticationPrincipal OrgPrincipal me,
                                          @PathVariable Long id,
                                          @RequestParam("file") MultipartFile file) {
        return Map.of("logoUrl", eventService.uploadLogo(me.getId(), id, file));
    }
}
