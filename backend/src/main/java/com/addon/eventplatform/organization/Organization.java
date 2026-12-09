package com.addon.eventplatform.organization;

import com.addon.eventplatform.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * An organization = one tenant account. It owns events and registrations, and
 * logs in with its own email + password. This is the root of all ownership:
 * every event is scoped to exactly one organization.
 */
@Entity
@Table(name = "organizations",
        uniqueConstraints = @UniqueConstraint(name = "uk_org_email", columnNames = "email"))
public class Organization extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String phone;

    /** BCrypt hash — never the plain password. */
    @Column(nullable = false)
    private String passwordHash;

    @Column(columnDefinition = "TEXT")
    private String description;

    /** Public URL path of the uploaded logo, e.g. /uploads/org-logos/xyz.png */
    private String logoUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.ORGANIZATION;

    /** Platform admin can deactivate an org (Module 10). Deactivated = cannot log in. */
    @Column(nullable = false)
    private boolean active = true;

    public Organization() {
    }

    // ----- getters / setters -----

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
