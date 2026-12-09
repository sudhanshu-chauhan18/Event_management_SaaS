package com.addon.eventplatform.landing;

import com.addon.eventplatform.common.BaseEntity;
import com.addon.eventplatform.event.Event;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * The customizable public page for an event. One per event. Holds the chosen
 * template, theme (colors/font) and hero text; the body is an ordered list of
 * {@link LandingSection}s the organizer can add, edit, reorder and remove.
 */
@Entity
@Table(name = "landing_pages")
public class LandingPage extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false, unique = true,
            foreignKey = @ForeignKey(name = "fk_landing_event"))
    private Event event;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TemplateType template = TemplateType.CLASSIC;

    // ----- Theme / appearance -----
    @Column(length = 20)
    private String primaryColor = "#4f46e5";
    @Column(length = 20)
    private String secondaryColor = "#06b6d4";
    @Column(length = 20)
    private String backgroundColor = "#ffffff";
    @Column(length = 20)
    private String textColor = "#0f172a";
    @Column(length = 60)
    private String fontFamily = "Inter";

    // ----- Hero -----
    private String heroHeading;
    private String heroSubheading;

    @OneToMany(mappedBy = "landingPage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<LandingSection> sections = new ArrayList<>();

    public LandingPage() {
    }

    public void addSection(LandingSection section) {
        section.setLandingPage(this);
        sections.add(section);
    }

    // ----- getters / setters -----

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public TemplateType getTemplate() {
        return template;
    }

    public void setTemplate(TemplateType template) {
        this.template = template;
    }

    public String getPrimaryColor() {
        return primaryColor;
    }

    public void setPrimaryColor(String primaryColor) {
        this.primaryColor = primaryColor;
    }

    public String getSecondaryColor() {
        return secondaryColor;
    }

    public void setSecondaryColor(String secondaryColor) {
        this.secondaryColor = secondaryColor;
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public String getTextColor() {
        return textColor;
    }

    public void setTextColor(String textColor) {
        this.textColor = textColor;
    }

    public String getFontFamily() {
        return fontFamily;
    }

    public void setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
    }

    public String getHeroHeading() {
        return heroHeading;
    }

    public void setHeroHeading(String heroHeading) {
        this.heroHeading = heroHeading;
    }

    public String getHeroSubheading() {
        return heroSubheading;
    }

    public void setHeroSubheading(String heroSubheading) {
        this.heroSubheading = heroSubheading;
    }

    public List<LandingSection> getSections() {
        return sections;
    }

    public void setSections(List<LandingSection> sections) {
        this.sections = sections;
    }
}
