package com.addon.eventplatform.ticket.dto;

import com.addon.eventplatform.ticket.TicketCategory;

import java.math.BigDecimal;

/**
 * A ticket category as returned to the organizer and the public page, including
 * the computed availability fields so the UI doesn't recompute them.
 */
public record TicketCategoryResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        boolean free,
        Integer capacity,
        int sold,
        Integer available,
        boolean soldOut,
        int sortOrder,
        boolean active
) {
    public static TicketCategoryResponse from(TicketCategory t) {
        return new TicketCategoryResponse(
                t.getId(), t.getName(), t.getDescription(), t.getPrice(), t.isFree(),
                t.getCapacity(), t.getSold(), t.available(), t.isSoldOut(),
                t.getSortOrder(), t.isActive());
    }
}
