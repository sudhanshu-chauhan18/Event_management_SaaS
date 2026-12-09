package com.addon.eventplatform.landing.dto;

import com.addon.eventplatform.landing.SectionType;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Create or update a section. {@code content} is free-form JSON for the type. */
public record SectionRequest(
        @NotNull SectionType sectionType,
        @Size(max = 200) String title,
        Boolean enabled,
        JsonNode content
) {
}
