package com.addon.eventplatform.form.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/** A full list of this event's field ids in the order they should appear. */
public record FieldReorderRequest(
        @NotEmpty List<Long> fieldIds
) {
}
