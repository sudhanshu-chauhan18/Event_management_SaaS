package com.addon.eventplatform.ticket;

import com.addon.eventplatform.common.exception.BadRequestException;
import com.addon.eventplatform.common.exception.ResourceNotFoundException;
import com.addon.eventplatform.event.Event;
import com.addon.eventplatform.event.EventService;
import com.addon.eventplatform.ticket.dto.TicketCategoryRequest;
import com.addon.eventplatform.ticket.dto.TicketCategoryResponse;
import com.addon.eventplatform.ticket.dto.TicketReorderRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Ticket-category management (Module 6). Every operation is routed through the
 * owning event (verified via {@link EventService#getOwned}), so an org can only
 * manage the tickets of an event it owns.
 *
 * <p>On first open, one default free "General Admission" category (unlimited
 * capacity) is seeded so every event has a working ticket out of the box.
 */
@Service
public class TicketCategoryService {

    private final TicketCategoryRepository ticketRepository;
    private final EventService eventService;

    public TicketCategoryService(TicketCategoryRepository ticketRepository, EventService eventService) {
        this.ticketRepository = ticketRepository;
        this.eventService = eventService;
    }

    @Transactional
    public List<TicketCategoryResponse> list(Long orgId, Long eventId) {
        Event event = eventService.getOwned(orgId, eventId); // 404 if not owned
        if (ticketRepository.countByEventId(eventId) == 0) {
            ticketRepository.save(new TicketCategory(event, "General Admission", BigDecimal.ZERO, null, 0));
        }
        return ticketRepository.findByEventIdOrderBySortOrderAsc(eventId)
                .stream().map(TicketCategoryResponse::from).toList();
    }

    @Transactional
    public TicketCategoryResponse add(Long orgId, Long eventId, TicketCategoryRequest req) {
        Event event = eventService.getOwned(orgId, eventId);
        int nextOrder = ticketRepository.findByEventIdOrderBySortOrderAsc(eventId)
                .stream().mapToInt(TicketCategory::getSortOrder).max().orElse(-1) + 1;
        TicketCategory ticket = new TicketCategory(event, req.name().trim(),
                normalizePrice(req.price()), req.capacity(), nextOrder);
        ticket.setDescription(req.description());
        ticket.setActive(req.active() == null || req.active());
        return TicketCategoryResponse.from(ticketRepository.save(ticket));
    }

    @Transactional
    public TicketCategoryResponse update(Long orgId, Long eventId, Long ticketId, TicketCategoryRequest req) {
        eventService.getOwned(orgId, eventId);
        TicketCategory ticket = ticketRepository.findByIdAndEventId(ticketId, eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket category not found"));
        // Capacity can't be cut below what's already been issued.
        if (req.capacity() != null && req.capacity() < ticket.getSold()) {
            throw new BadRequestException(
                    "Capacity cannot be below the " + ticket.getSold() + " ticket(s) already issued");
        }
        ticket.setName(req.name().trim());
        ticket.setDescription(req.description());
        ticket.setPrice(normalizePrice(req.price()));
        ticket.setCapacity(req.capacity());
        if (req.active() != null) ticket.setActive(req.active());
        return TicketCategoryResponse.from(ticketRepository.save(ticket));
    }

    @Transactional
    public void delete(Long orgId, Long eventId, Long ticketId) {
        eventService.getOwned(orgId, eventId);
        TicketCategory ticket = ticketRepository.findByIdAndEventId(ticketId, eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket category not found"));
        // Preserve registration integrity: a category with issued tickets can't be removed.
        if (ticket.getSold() > 0) {
            throw new BadRequestException(
                    "Cannot delete a category with tickets already issued; deactivate it instead");
        }
        ticketRepository.delete(ticket);
    }

    @Transactional
    public List<TicketCategoryResponse> reorder(Long orgId, Long eventId, TicketReorderRequest req) {
        eventService.getOwned(orgId, eventId);
        List<TicketCategory> tickets = ticketRepository.findByEventIdOrderBySortOrderAsc(eventId);
        List<Long> ids = req.ticketIds();
        if (ids.size() != tickets.size()) {
            throw new BadRequestException("Reorder must include every ticket category exactly once");
        }
        Map<Long, TicketCategory> byId = tickets.stream()
                .collect(Collectors.toMap(TicketCategory::getId, t -> t));
        for (int i = 0; i < ids.size(); i++) {
            TicketCategory t = byId.get(ids.get(i));
            if (t == null) throw new BadRequestException("Unknown ticket category id: " + ids.get(i));
            t.setSortOrder(i);
        }
        ticketRepository.saveAll(tickets);
        return tickets.stream()
                .sorted(java.util.Comparator.comparingInt(TicketCategory::getSortOrder))
                .map(TicketCategoryResponse::from).toList();
    }

    private BigDecimal normalizePrice(BigDecimal price) {
        return price == null ? BigDecimal.ZERO : price;
    }
}
