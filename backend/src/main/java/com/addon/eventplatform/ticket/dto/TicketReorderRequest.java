package com.addon.eventplatform.ticket.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/** A full list of this event's ticket-category ids in the order they should appear. */
public record TicketReorderRequest(
        @NotEmpty List<Long> ticketIds
) {
}
