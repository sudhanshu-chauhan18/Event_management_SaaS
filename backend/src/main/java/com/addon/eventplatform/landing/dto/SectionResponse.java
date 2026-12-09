package com.addon.eventplatform.landing.dto;

import com.addon.eventplatform.landing.LandingSection;
import com.addon.eventplatform.landing.SectionType;
import com.fasterxml.jackson.databind.JsonNode;

public record SectionResponse(
        Long id,
        SectionType sectionType,
        String title,
        int sortOrder,
        boolean enabled,
        JsonNode content
) {
    public static SectionResponse from(LandingSection s) {
        return new SectionResponse(
                s.getId(), s.getSectionType(), s.getTitle(),
                s.getSortOrder(), s.isEnabled(), s.getContent());
    }
}
