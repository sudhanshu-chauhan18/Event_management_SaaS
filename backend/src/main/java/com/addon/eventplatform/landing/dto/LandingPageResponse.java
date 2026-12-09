package com.addon.eventplatform.landing.dto;

import com.addon.eventplatform.landing.LandingPage;
import com.addon.eventplatform.landing.TemplateType;

import java.util.List;

/** The full landing page (settings + ordered sections) for the builder/preview. */
public record LandingPageResponse(
        Long id,
        Long eventId,
        TemplateType template,
        String primaryColor,
        String secondaryColor,
        String backgroundColor,
        String textColor,
        String fontFamily,
        String heroHeading,
        String heroSubheading,
        List<SectionResponse> sections
) {
    public static LandingPageResponse from(LandingPage p) {
        List<SectionResponse> sections = p.getSections().stream()
                .map(SectionResponse::from)
                .toList();
        return new LandingPageResponse(
                p.getId(),
                p.getEvent().getId(),
                p.getTemplate(),
                p.getPrimaryColor(),
                p.getSecondaryColor(),
                p.getBackgroundColor(),
                p.getTextColor(),
                p.getFontFamily(),
                p.getHeroHeading(),
                p.getHeroSubheading(),
                sections
        );
    }
}
