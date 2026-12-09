package com.addon.eventplatform.auth.dto;

import com.addon.eventplatform.organization.Organization;

import java.time.Instant;

/** Safe organization view returned to the client — never includes the password hash. */
public record OrgProfileResponse(
        Long id,
        String name,
        String email,
        String phone,
        String description,
        String logoUrl,
        String role,
        boolean active,
        Instant createdAt
) {
    public static OrgProfileResponse from(Organization org) {
        return new OrgProfileResponse(
                org.getId(),
                org.getName(),
                org.getEmail(),
                org.getPhone(),
                org.getDescription(),
                org.getLogoUrl(),
                org.getRole().name(),
                org.isActive(),
                org.getCreatedAt()
        );
    }
}
