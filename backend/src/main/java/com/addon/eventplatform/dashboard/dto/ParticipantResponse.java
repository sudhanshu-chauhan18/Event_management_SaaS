package com.addon.eventplatform.dashboard.dto;

import com.addon.eventplatform.registration.Registration;
import com.addon.eventplatform.registration.RegistrationStatus;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.Instant;

/**
 * One participant row for the organizer's event management view (Module 9).
 * Carries the extracted identity columns for the table plus the full answer
 * snapshot so a detail view can show every submitted field.
 */
public record ParticipantResponse(
        Long id,
        String registrationCode,
        String participantName,
        String participantEmail,
        String participantPhone,
        Long ticketCategoryId,
        String ticketName,
        RegistrationStatus status,
        JsonNode answers,
        Instant createdAt
) {
    public static ParticipantResponse from(Registration r) {
        return new ParticipantResponse(
                r.getId(),
                r.getRegistrationCode(),
                r.getParticipantName(),
                r.getParticipantEmail(),
                r.getParticipantPhone(),
                r.getTicketCategory() != null ? r.getTicketCategory().getId() : null,
                r.getTicketCategory() != null ? r.getTicketCategory().getName() : null,
                r.getStatus(),
                r.getAnswers(),
                r.getCreatedAt()
        );
    }
}
