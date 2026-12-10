package com.addon.eventplatform.ticket;

import com.addon.eventplatform.security.OrgPrincipal;
import com.addon.eventplatform.ticket.dto.TicketCategoryRequest;
import com.addon.eventplatform.ticket.dto.TicketCategoryResponse;
import com.addon.eventplatform.ticket.dto.TicketReorderRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Ticket-category endpoints, nested under an event. Everything is scoped to the
 * authenticated org via the event-ownership check in the service.
 */
@RestController
@RequestMapping("/api/events/{eventId}/tickets")
public class TicketCategoryController {

    private final TicketCategoryService service;

    public TicketCategoryController(TicketCategoryService service) {
        this.service = service;
    }

    @GetMapping
    public List<TicketCategoryResponse> list(@AuthenticationPrincipal OrgPrincipal me,
                                             @PathVariable Long eventId) {
        return service.list(me.getId(), eventId);
    }

    @PostMapping
    public TicketCategoryResponse add(@AuthenticationPrincipal OrgPrincipal me,
                                      @PathVariable Long eventId,
                                      @Valid @RequestBody TicketCategoryRequest req) {
        return service.add(me.getId(), eventId, req);
    }

    @PutMapping("/{ticketId}")
    public TicketCategoryResponse update(@AuthenticationPrincipal OrgPrincipal me,
                                         @PathVariable Long eventId,
                                         @PathVariable Long ticketId,
                                         @Valid @RequestBody TicketCategoryRequest req) {
        return service.update(me.getId(), eventId, ticketId, req);
    }

    @DeleteMapping("/{ticketId}")
    public void delete(@AuthenticationPrincipal OrgPrincipal me,
                       @PathVariable Long eventId,
                       @PathVariable Long ticketId) {
        service.delete(me.getId(), eventId, ticketId);
    }

    @PutMapping("/reorder")
    public List<TicketCategoryResponse> reorder(@AuthenticationPrincipal OrgPrincipal me,
                                                @PathVariable Long eventId,
                                                @Valid @RequestBody TicketReorderRequest req) {
        return service.reorder(me.getId(), eventId, req);
    }
}
