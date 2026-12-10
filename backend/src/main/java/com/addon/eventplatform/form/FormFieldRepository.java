package com.addon.eventplatform.form;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FormFieldRepository extends JpaRepository<FormField, Long> {

    /** All fields for an event, in display order. */
    List<FormField> findByEventIdOrderBySortOrderAsc(Long eventId);

    /** A single field, but only if it belongs to the given event. */
    Optional<FormField> findByIdAndEventId(Long id, Long eventId);

    long countByEventId(Long eventId);
}
