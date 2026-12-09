package com.addon.eventplatform.auth.dto;

/** Returned by signup/login: the JWT plus the organization's profile. */
public record AuthResponse(
        String token,
        String tokenType,
        OrgProfileResponse organization
) {
    public static AuthResponse of(String token, OrgProfileResponse org) {
        return new AuthResponse(token, "Bearer", org);
    }
}
