package com.addon.eventplatform.form.dto;

import com.addon.eventplatform.form.FieldType;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Create or update a registration-form field. {@code options} is a JSON array of
 * strings and is only meaningful for DROPDOWN / RADIO / CHECKBOX; the min/max
 * fields carry the optional custom validation rules.
 */
public record FormFieldRequest(
        @NotBlank @Size(max = 200) String label,
        @NotNull FieldType fieldType,
        Boolean required,
        @Size(max = 200) String placeholder,
        @Size(max = 500) String helpText,
        JsonNode options,
        Integer minLength,
        Integer maxLength,
        Double minValue,
        Double maxValue
) {
}
