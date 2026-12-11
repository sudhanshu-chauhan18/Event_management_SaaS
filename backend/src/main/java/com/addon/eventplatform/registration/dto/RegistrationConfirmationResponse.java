package com.addon.eventplatform.registration.dto;

import com.addon.eventplatform.registration.Registration;

/**
 * Shown on the confirmation screen after a successful registration. Carries the
 * unique code, a relative path to the QR ticket image, and a short summary.
 */
public record RegistrationConfirmationResponse(
        String registrationCode,
        String eventName,
        String ticketName,
        String participantName,
        String participantEmail,
        String qrUrl
) {
    public static RegistrationConfirmationResponse from(Registration r) {
        return new RegistrationConfirmationResponse(
                r.getRegistrationCode(),
                r.getEvent().getName(),
                r.getTicketCategory() != null ? r.getTicketCategory().getName() : null,
                r.getParticipantName(),
                r.getParticipantEmail(),
                "/api/public/registrations/" + r.getRegistrationCode() + "/qr"
        );
    }
}
