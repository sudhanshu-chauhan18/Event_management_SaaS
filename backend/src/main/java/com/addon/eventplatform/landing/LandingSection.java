package com.addon.eventplatform.landing;

import com.addon.eventplatform.common.BaseEntity;
import com.addon.eventplatform.common.JsonNodeConverter;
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
 * One block on the landing page (About, Schedule, Speakers, ...). The block's
 * structured data lives in {@code content} as JSON, so different section types
 * can hold different shapes without a table per type. {@code sortOrder} controls
 * vertical position; {@code enabled} toggles visibility without deleting.
 */
@Entity
@Table(name = "landing_sections")
public class LandingSection extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "landing_page_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_section_landing"))
    private LandingPage landingPage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SectionType sectionType;

    private String title;

    @Column(nullable = false)
    private int sortOrder;

    @Column(nullable = false)
    private boolean enabled = true;

    @Convert(converter = JsonNodeConverter.class)
    @Column(columnDefinition = "TEXT")
    private JsonNode content;

    public LandingSection() {
    }

    public LandingSection(SectionType sectionType, String title, int sortOrder) {
        this.sectionType = sectionType;
        this.title = title;
        this.sortOrder = sortOrder;
    }

    // ----- getters / setters -----

    public LandingPage getLandingPage() {
        return landingPage;
    }

    public void setLandingPage(LandingPage landingPage) {
        this.landingPage = landingPage;
    }

    public SectionType getSectionType() {
        return sectionType;
    }

    public void setSectionType(SectionType sectionType) {
        this.sectionType = sectionType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public JsonNode getContent() {
        return content;
    }

    public void setContent(JsonNode content) {
        this.content = content;
    }
}
