package com.addon.eventplatform.event;

import com.addon.eventplatform.common.BaseEntity;
import com.addon.eventplatform.organization.Organization;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * An event owned by exactly one organization. This is the hub the later modules
 * attach to: landing page, form fields, ticket categories and registrations all
 * reference an event.
 *
 * Fields added in later phases: slug + publishedAt (Phase 7, publishing),
 * registration window + capacity (Phase 6, tickets).
 */
@Entity
@Table(name = "events", indexes = {
        @Index(name = "idx_event_org", columnList = "organization_id"),
        @Index(name = "idx_event_status", columnList = "status")
})
public class Event extends BaseEntity {

    /** Owner. LAZY: we usually only need the id for scoping; loaded inside a transaction. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_event_org"))
    private Organization organization;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String category;

    private LocalDate eventDate;
    private LocalTime startTime;
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventMode mode = EventMode.OFFLINE;

    /** Physical location (offline events). */
    private String venue;

    /** Meeting link (online events). */
    private String onlineUrl;

    // ----- Organizer & contact details -----
    private String organizerName;
    private String organizerEmail;
    private String organizerPhone;
    private String contactEmail;
    private String contactPhone;

    // ----- Media -----
    private String bannerUrl;
    private String logoUrl;
    /** Promotional video link (bonus). */
    private String promoVideoUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status = EventStatus.DRAFT;

    /** Unguessable public identifier used in the shareable link; set on first publish. */
    @Column(unique = true)
    private String publicSlug;

    /** When the event was first published (null while never published). */
    private Instant publishedAt;

    // ----- Registration window & cap (Module 6) -----
    /** Registration opens on this date (null = open as soon as published). */
    private LocalDate registrationStart;
    /** Registration closes after this date, inclusive (null = no end date). */
    private LocalDate registrationEnd;
    /** Hard cap on total registrations across all tickets (null = no event-level cap). */
    private Integer maxRegistrations;

    public Event() {
    }

    /** Whether the registration date window currently allows sign-ups. */
    public boolean registrationWindowOpen(LocalDate today) {
        if (registrationStart != null && today.isBefore(registrationStart)) return false;
        if (registrationEnd != null && today.isAfter(registrationEnd)) return false;
        return true;
    }

    // ----- getters / setters -----

    public Organization getOrganization() {
        return organization;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public EventMode getMode() {
        return mode;
    }

    public void setMode(EventMode mode) {
        this.mode = mode;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getOnlineUrl() {
        return onlineUrl;
    }

    public void setOnlineUrl(String onlineUrl) {
        this.onlineUrl = onlineUrl;
    }

    public String getOrganizerName() {
        return organizerName;
    }

    public void setOrganizerName(String organizerName) {
        this.organizerName = organizerName;
    }

    public String getOrganizerEmail() {
        return organizerEmail;
    }

    public void setOrganizerEmail(String organizerEmail) {
        this.organizerEmail = organizerEmail;
    }

    public String getOrganizerPhone() {
        return organizerPhone;
    }

    public void setOrganizerPhone(String organizerPhone) {
        this.organizerPhone = organizerPhone;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getBannerUrl() {
        return bannerUrl;
    }

    public void setBannerUrl(String bannerUrl) {
        this.bannerUrl = bannerUrl;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getPromoVideoUrl() {
        return promoVideoUrl;
    }

    public void setPromoVideoUrl(String promoVideoUrl) {
        this.promoVideoUrl = promoVideoUrl;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }

    public String getPublicSlug() {
        return publicSlug;
    }

    public void setPublicSlug(String publicSlug) {
        this.publicSlug = publicSlug;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    public LocalDate getRegistrationStart() {
        return registrationStart;
    }

    public void setRegistrationStart(LocalDate registrationStart) {
        this.registrationStart = registrationStart;
    }

    public LocalDate getRegistrationEnd() {
        return registrationEnd;
    }

    public void setRegistrationEnd(LocalDate registrationEnd) {
        this.registrationEnd = registrationEnd;
    }

    public Integer getMaxRegistrations() {
        return maxRegistrations;
    }

    public void setMaxRegistrations(Integer maxRegistrations) {
        this.maxRegistrations = maxRegistrations;
    }
}
