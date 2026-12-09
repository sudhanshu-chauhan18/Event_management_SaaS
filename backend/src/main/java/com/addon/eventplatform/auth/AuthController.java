package com.addon.eventplatform.auth;

import com.addon.eventplatform.auth.dto.AuthResponse;
import com.addon.eventplatform.auth.dto.LoginRequest;
import com.addon.eventplatform.auth.dto.OrgProfileResponse;
import com.addon.eventplatform.auth.dto.SignupRequest;
import com.addon.eventplatform.security.OrgPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * Authentication endpoints:
 *  POST /api/auth/signup  (multipart: fields + optional logo) -> token + profile
 *  POST /api/auth/login   (JSON)                              -> token + profile
 *  GET  /api/auth/me       (authenticated)                    -> current profile
 *  POST /api/auth/logout   (stateless; client discards token)
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping(value = "/signup", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse signup(@Valid SignupRequest request,
                               @RequestParam(value = "logo", required = false) MultipartFile logo) {
        return authService.signup(request, logo);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public OrgProfileResponse me(@AuthenticationPrincipal OrgPrincipal principal) {
        return authService.me(principal.getId());
    }

    /**
     * Logout is a client-side action for stateless JWT (discard the token). This
     * endpoint exists so the frontend has something to call; it always succeeds.
     */
    @PostMapping("/logout")
    public Map<String, String> logout() {
        return Map.of("message", "Logged out");
    }
}
