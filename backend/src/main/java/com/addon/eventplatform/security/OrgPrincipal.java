package com.addon.eventplatform.security;

import com.addon.eventplatform.organization.Organization;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * The authenticated principal. Wraps the {@link Organization} so controllers can
 * read the current tenant via {@code @AuthenticationPrincipal OrgPrincipal}.
 * The role becomes a Spring Security authority ("ROLE_ORGANIZATION"/"ROLE_ADMIN").
 */
public class OrgPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String passwordHash;
    private final String role;
    private final boolean active;

    public OrgPrincipal(Organization org) {
        this.id = org.getId();
        this.email = org.getEmail();
        this.passwordHash = org.getPasswordHash();
        this.role = org.getRole().name();
        this.active = org.isActive();
    }

    public Long getId() {
        return id;
    }

    public String getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return active; // deactivated orgs are rejected by Spring Security
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
}
