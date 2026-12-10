package com.addon.eventplatform.form;

import com.addon.eventplatform.common.BaseEntity;
import com.addon.eventplatform.common.JsonNodeConverter;
import com.addon.eventplatform.event.Event;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * One field on an event's registration form (Module 5). Each event owns an ordered
 * list of these, letting organizers choose exactly what to collect.
 *
 * <p>{@code options} holds the choices for DROPDOWN / RADIO / CHECKBOX as a JSON
 * array of strings (null for other types). The nullable {@code minLength},
 * {@code maxLength}, {@code minValue} and {@code maxValue} columns carry the bonus
 * "custom rules" (length limits for text, numeric range for NUMBER); required/email/
 * phone validation is intrinsic to the field type and the {@code required} flag.
 */
@Entity
@Table(name = "form_fields")
public class FormField extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_field_event"))
    private Event event;

    @Column(nullable = false, length = 200)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FieldType fieldType;

    @Column(nullable = false)
    private boolean required = false;

    @Column(nullable = false)
    private int sortOrder;

    @Column(length = 200)
    private String placeholder;

    @Column(length = 500)
    private String helpText;

    /** JSON array of option labels, used only by the choice field types. */
    @Convert(converter = JsonNodeConverter.class)
    @Column(columnDefinition = "TEXT")
    private JsonNode options;

    // ----- bonus validation rules (all optional) -----
    private Integer minLength;
    private Integer maxLength;
    private Double minValue;
    private Double maxValue;

    public FormField() {
    }

    public FormField(Event event, String label, FieldType fieldType, boolean required, int sortOrder) {
        this.event = event;
        this.label = label;
        this.fieldType = fieldType;
        this.required = required;
        this.sortOrder = sortOrder;
    }

    // ----- getters / setters -----

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public FieldType getFieldType() {
        return fieldType;
    }

    public void setFieldType(FieldType fieldType) {
        this.fieldType = fieldType;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getPlaceholder() {
        return placeholder;
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
    }

    public String getHelpText() {
        return helpText;
    }

    public void setHelpText(String helpText) {
        this.helpText = helpText;
    }

    public JsonNode getOptions() {
        return options;
    }

    public void setOptions(JsonNode options) {
        this.options = options;
    }

    public Integer getMinLength() {
        return minLength;
    }

    public void setMinLength(Integer minLength) {
        this.minLength = minLength;
    }

    public Integer getMaxLength() {
        return maxLength;
    }

    public void setMaxLength(Integer maxLength) {
        this.maxLength = maxLength;
    }

    public Double getMinValue() {
        return minValue;
    }

    public void setMinValue(Double minValue) {
        this.minValue = minValue;
    }

    public Double getMaxValue() {
        return maxValue;
    }

    public void setMaxValue(Double maxValue) {
        this.maxValue = maxValue;
    }
}
