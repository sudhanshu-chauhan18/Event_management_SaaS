package com.addon.eventplatform.auth;

import com.addon.eventplatform.auth.dto.AuthResponse;
import com.addon.eventplatform.auth.dto.LoginRequest;
import com.addon.eventplatform.auth.dto.OrgProfileResponse;
import com.addon.eventplatform.auth.dto.SignupRequest;
import com.addon.eventplatform.common.exception.ApiException;
import com.addon.eventplatform.common.exception.ResourceNotFoundException;
import com.addon.eventplatform.organization.Organization;
import com.addon.eventplatform.organization.OrganizationRepository;
import com.addon.eventplatform.organization.Role;
import com.addon.eventplatform.security.JwtService;
import com.addon.eventplatform.storage.StorageService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Registration + login logic. Passwords are BCrypt-hashed before storage, and a
 * JWT is issued on success. The password hash never leaves this layer.
 */
@Service
public class AuthService {

    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StorageService storageService;

    public AuthService(OrganizationRepository organizationRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       StorageService storageService) {
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.storageService = storageService;
    }

    @Transactional
    public AuthResponse signup(SignupRequest req, MultipartFile logo) {
        String email = req.getEmail().trim().toLowerCase();
        if (organizationRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }

        Organization org = new Organization();
        org.setName(req.getName().trim());
        org.setEmail(email);
        org.setPhone(req.getPhone().trim());
        org.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        org.setDescription(req.getDescription());
        org.setRole(Role.ORGANIZATION);
        org.setActive(true);

        if (logo != null && !logo.isEmpty()) {
            org.setLogoUrl(storageService.storeImage(logo, "org-logos"));
        }

        organizationRepository.save(org);
        return buildAuthResponse(org);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        Organization org = organizationRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(req.password(), org.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        if (!org.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "This account has been deactivated. Contact the platform administrator.");
        }
        return buildAuthResponse(org);
    }

    @Transactional(readOnly = true)
    public OrgProfileResponse me(Long orgId) {
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        return OrgProfileResponse.from(org);
    }

    private AuthResponse buildAuthResponse(Organization org) {
        String token = jwtService.generateToken(org.getId(), org.getEmail(), org.getRole().name());
        return AuthResponse.of(token, OrgProfileResponse.from(org));
    }
}
