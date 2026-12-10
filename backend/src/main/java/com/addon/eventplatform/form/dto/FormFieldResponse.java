package com.addon.eventplatform.form.dto;

import com.addon.eventplatform.form.FieldType;
import com.addon.eventplatform.form.FormField;
import com.fasterxml.jackson.databind.JsonNode;

/** A registration-form field as returned to the builder and the public form. */
public record FormFieldResponse(
        Long id,
        String label,
        FieldType fieldType,
        boolean required,
        int sortOrder,
        String placeholder,
        String helpText,
        JsonNode options,
        Integer minLength,
        Integer maxLength,
        Double minValue,
        Double maxValue
) {
    public static FormFieldResponse from(FormField f) {
        return new FormFieldResponse(
                f.getId(), f.getLabel(), f.getFieldType(), f.isRequired(), f.getSortOrder(),
                f.getPlaceholder(), f.getHelpText(), f.getOptions(),
                f.getMinLength(), f.getMaxLength(), f.getMinValue(), f.getMaxValue());
    }
}
