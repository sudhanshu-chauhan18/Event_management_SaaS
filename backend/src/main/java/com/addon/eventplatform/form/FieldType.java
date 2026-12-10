package com.addon.eventplatform.form;

/**
 * The input types an organization can add to a registration form (brief, Module 5).
 * DROPDOWN / RADIO / CHECKBOX use the field's {@code options}. FILE is a bonus.
 */
public enum FieldType {
    SHORT_TEXT,
    LONG_TEXT,
    EMAIL,
    PHONE,
    NUMBER,
    DROPDOWN,
    RADIO,
    CHECKBOX,
    DATE,
    FILE;

    /** True for the choice types that require a list of options. */
    public boolean needsOptions() {
        return this == DROPDOWN || this == RADIO || this == CHECKBOX;
    }
}
