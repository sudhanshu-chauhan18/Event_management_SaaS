package com.addon.eventplatform.ticket.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Create or update a ticket category. {@code price} 0 = free; {@code capacity}
 * null = unlimited.
 */
public record TicketCategoryRequest(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 500) String description,
        @DecimalMin(value = "0.0", message = "Price cannot be negative") BigDecimal price,
        @Min(value = 1, message = "Capacity must be at least 1") Integer capacity,
        Boolean active
) {
}
