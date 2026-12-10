package com.addon.eventplatform.form;

import com.addon.eventplatform.common.exception.BadRequestException;
import com.addon.eventplatform.common.exception.ResourceNotFoundException;
import com.addon.eventplatform.event.Event;
import com.addon.eventplatform.event.EventService;
import com.addon.eventplatform.form.dto.FieldReorderRequest;
import com.addon.eventplatform.form.dto.FormFieldRequest;
import com.addon.eventplatform.form.dto.FormFieldResponse;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * The registration-form builder's logic (Module 5). Every operation is routed
 * through the owning event (verified via {@link EventService#getOwned}), so an
 * org can only edit the form of an event it owns.
 *
 * <p>When an event's form is first opened, three sensible default fields are
 * seeded (Full Name, Email, Phone) so there is always a usable form to start
 * from; organizers can then add, edit, remove and reorder freely.
 */
@Service
public class FormFieldService {

    private final FormFieldRepository fieldRepository;
    private final EventService eventService;

    public FormFieldService(FormFieldRepository fieldRepository, EventService eventService) {
        this.fieldRepository = fieldRepository;
        this.eventService = eventService;
    }

    /** List the event's form fields, seeding defaults the first time. */
    @Transactional
    public List<FormFieldResponse> list(Long orgId, Long eventId) {
        Event event = eventService.getOwned(orgId, eventId); // 404 if not owned
        if (fieldRepository.countByEventId(eventId) == 0) {
            seedDefaults(event);
        }
        return fieldRepository.findByEventIdOrderBySortOrderAsc(eventId)
                .stream().map(FormFieldResponse::from).toList();
    }

    @Transactional
    public FormFieldResponse add(Long orgId, Long eventId, FormFieldRequest req) {
        Event event = eventService.getOwned(orgId, eventId);
        validate(req);
        int nextOrder = fieldRepository.findByEventIdOrderBySortOrderAsc(eventId)
                .stream().mapToInt(FormField::getSortOrder).max().orElse(-1) + 1;
        FormField field = new FormField(event, req.label().trim(), req.fieldType(),
                Boolean.TRUE.equals(req.required()), nextOrder);
        apply(field, req);
        return FormFieldResponse.from(fieldRepository.save(field));
    }

    @Transactional
    public FormFieldResponse update(Long orgId, Long eventId, Long fieldId, FormFieldRequest req) {
        eventService.getOwned(orgId, eventId);
        validate(req);
        FormField field = fieldRepository.findByIdAndEventId(fieldId, eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Field not found"));
        field.setLabel(req.label().trim());
        field.setFieldType(req.fieldType());
        field.setRequired(Boolean.TRUE.equals(req.required()));
        apply(field, req);
        return FormFieldResponse.from(fieldRepository.save(field));
    }

    @Transactional
    public void delete(Long orgId, Long eventId, Long fieldId) {
        eventService.getOwned(orgId, eventId);
        FormField field = fieldRepository.findByIdAndEventId(fieldId, eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Field not found"));
        fieldRepository.delete(field);
    }

    /** Apply a new order given the full list of this event's field ids. */
    @Transactional
    public List<FormFieldResponse> reorder(Long orgId, Long eventId, FieldReorderRequest req) {
        eventService.getOwned(orgId, eventId);
        List<FormField> fields = fieldRepository.findByEventIdOrderBySortOrderAsc(eventId);
        List<Long> ids = req.fieldIds();
        if (ids.size() != fields.size()) {
            throw new BadRequestException("Reorder must include every field exactly once");
        }
        Map<Long, FormField> byId = fields.stream()
                .collect(Collectors.toMap(FormField::getId, f -> f));
        for (int i = 0; i < ids.size(); i++) {
            FormField f = byId.get(ids.get(i));
            if (f == null) throw new BadRequestException("Unknown field id: " + ids.get(i));
            f.setSortOrder(i);
        }
        fieldRepository.saveAll(fields);
        return fields.stream()
                .sorted(java.util.Comparator.comparingInt(FormField::getSortOrder))
                .map(FormFieldResponse::from).toList();
    }

    // ----- helpers -----

    private void seedDefaults(Event event) {
        fieldRepository.save(new FormField(event, "Full Name", FieldType.SHORT_TEXT, true, 0));
        fieldRepository.save(new FormField(event, "Email", FieldType.EMAIL, true, 1));
        fieldRepository.save(new FormField(event, "Phone", FieldType.PHONE, true, 2));
    }

    /** Copy the editable, type-specific attributes from the request onto the field. */
    private void apply(FormField field, FormFieldRequest req) {
        field.setPlaceholder(req.placeholder());
        field.setHelpText(req.helpText());
        // Options only apply to choice types; clear them otherwise so stale data can't linger.
        field.setOptions(req.fieldType().needsOptions() ? req.options() : null);
        field.setMinLength(req.minLength());
        field.setMaxLength(req.maxLength());
        field.setMinValue(req.minValue());
        field.setMaxValue(req.maxValue());
    }

    /** Guard the field definition itself (not a participant's answer). */
    private void validate(FormFieldRequest req) {
        if (req.fieldType().needsOptions()) {
            JsonNode opts = req.options();
            if (opts == null || !opts.isArray() || opts.isEmpty()) {
                throw new BadRequestException(
                        req.fieldType() + " fields need at least one option");
            }
        }
        if (req.minLength() != null && req.maxLength() != null
                && req.minLength() > req.maxLength()) {
            throw new BadRequestException("Min length cannot exceed max length");
        }
        if (req.minValue() != null && req.maxValue() != null
                && req.minValue() > req.maxValue()) {
            throw new BadRequestException("Min value cannot exceed max value");
        }
    }
}
