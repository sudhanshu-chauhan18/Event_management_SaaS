package com.addon.eventplatform.form;

import com.addon.eventplatform.form.dto.FieldReorderRequest;
import com.addon.eventplatform.form.dto.FormFieldRequest;
import com.addon.eventplatform.form.dto.FormFieldResponse;
import com.addon.eventplatform.security.OrgPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Registration-form builder endpoints, nested under an event. Everything is
 * scoped to the authenticated org via the event-ownership check in the service.
 */
@RestController
@RequestMapping("/api/events/{eventId}/form-fields")
public class FormFieldController {

    private final FormFieldService service;

    public FormFieldController(FormFieldService service) {
        this.service = service;
    }

    /** List the event's fields (seeding defaults on first access). */
    @GetMapping
    public List<FormFieldResponse> list(@AuthenticationPrincipal OrgPrincipal me,
                                        @PathVariable Long eventId) {
        return service.list(me.getId(), eventId);
    }

    @PostMapping
    public FormFieldResponse add(@AuthenticationPrincipal OrgPrincipal me,
                                 @PathVariable Long eventId,
                                 @Valid @RequestBody FormFieldRequest req) {
        return service.add(me.getId(), eventId, req);
    }

    @PutMapping("/{fieldId}")
    public FormFieldResponse update(@AuthenticationPrincipal OrgPrincipal me,
                                    @PathVariable Long eventId,
                                    @PathVariable Long fieldId,
                                    @Valid @RequestBody FormFieldRequest req) {
        return service.update(me.getId(), eventId, fieldId, req);
    }

    @DeleteMapping("/{fieldId}")
    public void delete(@AuthenticationPrincipal OrgPrincipal me,
                       @PathVariable Long eventId,
                       @PathVariable Long fieldId) {
        service.delete(me.getId(), eventId, fieldId);
    }

    @PutMapping("/reorder")
    public List<FormFieldResponse> reorder(@AuthenticationPrincipal OrgPrincipal me,
                                           @PathVariable Long eventId,
                                           @Valid @RequestBody FieldReorderRequest req) {
        return service.reorder(me.getId(), eventId, req);
    }
}
