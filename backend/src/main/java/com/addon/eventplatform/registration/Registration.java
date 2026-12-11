package com.addon.eventplatform.registration;

import com.addon.eventplatform.common.BaseEntity;
import com.addon.eventplatform.common.JsonNodeConverter;
import com.addon.eventplatform.event.Event;
import com.addon.eventplatform.ticket.TicketCategory;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * One participant's registration for an event (Module 8). The full submitted form
 * is stored in {@code answers} as JSON — a snapshot of label + value per field — so
 * later edits to the form never corrupt historical records. Name / email / phone
 * are also pulled out into dedicated columns to power the dashboard's search and
 * filter (Module 9).
 */
@Entity
@Table(name = "registrations", indexes = {
        @Index(name = "idx_reg_event", columnList = "event_id"),
        @Index(name = "idx_reg_code", columnList = "registrationCode")
})
public class Registration extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_reg_event"))
    private Event event;

    /** The chosen ticket category (null only if the event had no active tickets). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_category_id",
            foreignKey = @ForeignKey(name = "fk_reg_ticket"))
    private TicketCategory ticketCategory;

    /** Human-friendly unique id shown to the participant, e.g. REG-3F9A2C71. */
    @Column(nullable = false, unique = true, length = 40)
    private String registrationCode;

    // Extracted for search/display (Module 9); the authoritative data is in answers.
    private String participantName;
    private String participantEmail;
    private String participantPhone;

    /** JSON array: [{ fieldId, label, type, value }] — the full submission snapshot. */
    @Convert(converter = JsonNodeConverter.class)
    @Column(columnDefinition = "TEXT")
    private JsonNode answers;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RegistrationStatus status = RegistrationStatus.CONFIRMED;

    public Registration() {
    }

    // ----- getters / setters -----

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public TicketCategory getTicketCategory() {
        return ticketCategory;
    }

    public void setTicketCategory(TicketCategory ticketCategory) {
        this.ticketCategory = ticketCategory;
    }

    public String getRegistrationCode() {
        return registrationCode;
    }

    public void setRegistrationCode(String registrationCode) {
        this.registrationCode = registrationCode;
    }

    public String getParticipantName() {
        return participantName;
    }

    public void setParticipantName(String participantName) {
        this.participantName = participantName;
    }

    public String getParticipantEmail() {
        return participantEmail;
    }

    public void setParticipantEmail(String participantEmail) {
        this.participantEmail = participantEmail;
    }

    public String getParticipantPhone() {
        return participantPhone;
    }

    public void setParticipantPhone(String participantPhone) {
        this.participantPhone = participantPhone;
    }

    public JsonNode getAnswers() {
        return answers;
    }

    public void setAnswers(JsonNode answers) {
        this.answers = answers;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public void setStatus(RegistrationStatus status) {
        this.status = status;
    }
}
