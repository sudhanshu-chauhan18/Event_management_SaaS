package com.addon.eventplatform.landing.dto;

import com.addon.eventplatform.landing.TemplateType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Page-level appearance + hero settings (not the sections). */
public record LandingSettingsRequest(
        @NotNull TemplateType template,
        @Size(max = 20) String primaryColor,
        @Size(max = 20) String secondaryColor,
        @Size(max = 20) String backgroundColor,
        @Size(max = 20) String textColor,
        @Size(max = 60) String fontFamily,
        @Size(max = 200) String heroHeading,
        @Size(max = 300) String heroSubheading
) {
}
