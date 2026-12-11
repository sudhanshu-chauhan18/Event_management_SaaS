package com.addon.eventplatform.registration;

import com.addon.eventplatform.common.exception.BadRequestException;
import com.addon.eventplatform.common.exception.ResourceNotFoundException;
import com.addon.eventplatform.event.Event;
import com.addon.eventplatform.event.EventRepository;
import com.addon.eventplatform.event.EventStatus;
import com.addon.eventplatform.form.FieldType;
import com.addon.eventplatform.form.FormField;
import com.addon.eventplatform.form.FormFieldRepository;
import com.addon.eventplatform.notification.EmailService;
import com.addon.eventplatform.registration.dto.RegistrationConfirmationResponse;
import com.addon.eventplatform.registration.dto.RegistrationRequest;
import com.addon.eventplatform.ticket.TicketCategory;
import com.addon.eventplatform.ticket.TicketCategoryRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Participant registration (Module 8). Runs the full server-side gate — event is
 * published and open, within the registration window, under the event cap, a valid
 * ticket is chosen and in stock — then validates every answer, claims a seat
 * atomically, stores the registration with a unique code, and emails a confirmation.
 */
@Service
public class RegistrationService {

    private static final Pattern EMAIL_RE = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE_RE = Pattern.compile("^[+]?[\\d\\s()-]{7,20}$");

    private final EventRepository eventRepository;
    private final FormFieldRepository formFieldRepository;
    private final TicketCategoryRepository ticketRepository;
    private final RegistrationRepository registrationRepository;
    private final EmailService emailService;
    private final ObjectMapper objectMapper;
    private final String frontendUrl;

    public RegistrationService(EventRepository eventRepository,
                               FormFieldRepository formFieldRepository,
                               TicketCategoryRepository ticketRepository,
                               RegistrationRepository registrationRepository,
                               EmailService emailService,
                               ObjectMapper objectMapper,
                               @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl) {
        this.eventRepository = eventRepository;
        this.formFieldRepository = formFieldRepository;
        this.ticketRepository = ticketRepository;
        this.registrationRepository = registrationRepository;
        this.emailService = emailService;
        this.objectMapper = objectMapper;
        this.frontendUrl = frontendUrl;
    }

    @Transactional
    public RegistrationConfirmationResponse register(String slug, RegistrationRequest req) {
        Event event = eventRepository.findByPublicSlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        // --- gate: the event must be open to the public and accepting sign-ups ---
        if (event.getStatus() == EventStatus.CLOSED) {
            throw new BadRequestException("Registration is closed for this event");
        }
        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new ResourceNotFoundException("Event not found"); // draft/cancelled/taken-down: not public
        }
        LocalDate today = LocalDate.now();
        if (event.getRegistrationStart() != null && today.isBefore(event.getRegistrationStart())) {
            throw new BadRequestException("Registration has not opened yet");
        }
        if (event.getRegistrationEnd() != null && today.isAfter(event.getRegistrationEnd())) {
            throw new BadRequestException("Registration has closed");
        }
        if (event.getMaxRegistrations() != null
                && registrationRepository.countByEventId(event.getId()) >= event.getMaxRegistrations()) {
            throw new BadRequestException("This event is full");
        }

        // --- choose ticket (required only if the event has active tickets) ---
        List<TicketCategory> active = ticketRepository.findByEventIdOrderBySortOrderAsc(event.getId())
                .stream().filter(TicketCategory::isActive).toList();
        TicketCategory ticket = null;
        if (!active.isEmpty()) {
            if (req.ticketCategoryId() == null) {
                throw new BadRequestException("Please choose a ticket category");
            }
            ticket = active.stream()
                    .filter(t -> t.getId().equals(req.ticketCategoryId()))
                    .findFirst()
                    .orElseThrow(() -> new BadRequestException("Invalid ticket category"));
        }

        // --- validate answers against the form definition (server-side) ---
        List<FormField> fields = formFieldRepository.findByEventIdOrderBySortOrderAsc(event.getId());
        Map<Long, JsonNode> answers = req.answers() == null ? Map.of() : req.answers();
        Extracted extracted = validateAndBuild(fields, answers);

        // --- claim a seat atomically (no oversell), only after validation passes ---
        if (ticket != null) {
            int claimed = ticketRepository.claimSeat(ticket.getId());
            if (claimed == 0) {
                throw new BadRequestException("The selected ticket is sold out");
            }
        }

        Registration reg = new Registration();
        reg.setEvent(event);
        reg.setTicketCategory(ticket);
        reg.setRegistrationCode(uniqueCode());
        reg.setParticipantName(extracted.name);
        reg.setParticipantEmail(extracted.email);
        reg.setParticipantPhone(extracted.phone);
        reg.setAnswers(extracted.answers);
        Registration saved = registrationRepository.save(reg);

        sendConfirmation(saved, event, ticket, slug);
        return RegistrationConfirmationResponse.from(saved);
    }

    // ----- validation + answer snapshot -----

    private record Extracted(ArrayNode answers, String name, String email, String phone) {
    }

    private Extracted validateAndBuild(List<FormField> fields, Map<Long, JsonNode> answers) {
        List<String> errors = new ArrayList<>();
        ArrayNode snapshot = objectMapper.createArrayNode();
        String name = null, email = null, phone = null;

        for (FormField f : fields) {
            JsonNode raw = answers.get(f.getId());
            boolean isArray = raw != null && raw.isArray();
            String text = textValue(raw);
            boolean empty = isArray ? raw.isEmpty() : text.isBlank();

            if (f.isRequired() && empty) {
                errors.add(f.getLabel() + " is required");
            } else if (!empty) {
                validateValue(f, text, errors);
            }

            // snapshot every field (label + value) for a stable historical record
            ObjectNode node = snapshot.addObject();
            node.put("fieldId", f.getId());
            node.put("label", f.getLabel());
            node.put("type", f.getFieldType().name());
            if (isArray) node.set("value", raw);
            else node.put("value", text);

            // pull out identity fields for search/display
            if (!empty) {
                if (f.getFieldType() == FieldType.EMAIL && email == null) email = text;
                if (f.getFieldType() == FieldType.PHONE && phone == null) phone = text;
                if (name == null && f.getLabel().toLowerCase().contains("name")) name = text;
            }
        }
        // fallback: first non-empty short-text as the name if no "name"-labelled field matched
        if (name == null) {
            for (FormField f : fields) {
                if (f.getFieldType() == FieldType.SHORT_TEXT) {
                    String t = textValue(answers.get(f.getId()));
                    if (!t.isBlank()) { name = t; break; }
                }
            }
        }

        if (!errors.isEmpty()) {
            throw new BadRequestException(String.join("; ", errors));
        }
        return new Extracted(snapshot, name, email, phone);
    }

    private void validateValue(FormField f, String text, List<String> errors) {
        switch (f.getFieldType()) {
            case EMAIL -> {
                if (!EMAIL_RE.matcher(text).matches()) errors.add(f.getLabel() + ": invalid email");
            }
            case PHONE -> {
                if (!PHONE_RE.matcher(text).matches()) errors.add(f.getLabel() + ": invalid phone number");
            }
            case NUMBER -> {
                try {
                    double n = Double.parseDouble(text);
                    if (f.getMinValue() != null && n < f.getMinValue())
                        errors.add(f.getLabel() + ": must be at least " + f.getMinValue());
                    if (f.getMaxValue() != null && n > f.getMaxValue())
                        errors.add(f.getLabel() + ": must be at most " + f.getMaxValue());
                } catch (NumberFormatException e) {
                    errors.add(f.getLabel() + ": must be a number");
                }
            }
            case SHORT_TEXT, LONG_TEXT -> {
                if (f.getMinLength() != null && text.length() < f.getMinLength())
                    errors.add(f.getLabel() + ": at least " + f.getMinLength() + " characters");
                if (f.getMaxLength() != null && text.length() > f.getMaxLength())
                    errors.add(f.getLabel() + ": at most " + f.getMaxLength() + " characters");
            }
            default -> { /* DROPDOWN/RADIO/CHECKBOX/DATE/FILE: presence check is enough here */ }
        }
    }

    private String textValue(JsonNode node) {
        if (node == null || node.isNull()) return "";
        if (node.isArray()) {
            List<String> parts = new ArrayList<>();
            node.forEach(n -> parts.add(n.asText()));
            return String.join(", ", parts);
        }
        return node.asText().trim();
    }

    private String uniqueCode() {
        for (int i = 0; i < 20; i++) {
            String code = "REG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            if (!registrationRepository.existsByRegistrationCode(code)) return code;
        }
        return "REG-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }

    private void sendConfirmation(Registration reg, Event event, TicketCategory ticket, String slug) {
        if (reg.getParticipantEmail() == null) return;
        String body = """
                Hi %s,

                Your registration for "%s" is confirmed.

                Registration ID: %s%s

                Keep this ID handy — you can show the QR code on your confirmation page at entry.
                Event page: %s/e/%s

                See you there!
                """.formatted(
                reg.getParticipantName() != null ? reg.getParticipantName() : "there",
                event.getName(),
                reg.getRegistrationCode(),
                ticket != null ? "\nTicket: " + ticket.getName() : "",
                frontendUrl, slug);
        emailService.send(reg.getParticipantEmail(),
                "Registration confirmed: " + event.getName(), body);
    }
}
