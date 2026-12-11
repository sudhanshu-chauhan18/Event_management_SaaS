package com.addon.eventplatform.registration.dto;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.Map;

/**
 * A public registration submission. {@code answers} is keyed by form-field id;
 * each value is the raw submitted value (string, number, or array for checkboxes).
 * {@code ticketCategoryId} is the chosen ticket (required when the event has active
 * tickets).
 */
public record RegistrationRequest(
        Long ticketCategoryId,
        Map<Long, JsonNode> answers
) {
}
