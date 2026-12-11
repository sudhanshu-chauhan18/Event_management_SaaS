package com.addon.eventplatform.publicsite;

import com.addon.eventplatform.common.exception.ResourceNotFoundException;
import com.addon.eventplatform.notification.QrCodeService;
import com.addon.eventplatform.registration.RegistrationRepository;
import com.addon.eventplatform.registration.RegistrationService;
import com.addon.eventplatform.registration.dto.RegistrationConfirmationResponse;
import com.addon.eventplatform.registration.dto.RegistrationRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Anonymous registration endpoints (permitted via {@code /api/public/**}).
 * Participants register for a published event and fetch their confirmation + QR
 * ticket by registration code — all without logging in.
 */
@RestController
@RequestMapping("/api/public")
public class PublicRegistrationController {

    private final RegistrationService registrationService;
    private final RegistrationRepository registrationRepository;
    private final QrCodeService qrCodeService;

    public PublicRegistrationController(RegistrationService registrationService,
                                        RegistrationRepository registrationRepository,
                                        QrCodeService qrCodeService) {
        this.registrationService = registrationService;
        this.registrationRepository = registrationRepository;
        this.qrCodeService = qrCodeService;
    }

    @PostMapping("/events/{slug}/register")
    public RegistrationConfirmationResponse register(@PathVariable String slug,
                                                     @RequestBody RegistrationRequest req) {
        return registrationService.register(slug, req);
    }

    @GetMapping("/registrations/{code}")
    public RegistrationConfirmationResponse confirmation(@PathVariable String code) {
        // Fetch-join the event + ticket so the DTO builds outside an open session.
        return registrationRepository.findByRegistrationCodeWithRefs(code)
                .map(RegistrationConfirmationResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found"));
    }

    @GetMapping(value = "/registrations/{code}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qr(@PathVariable String code) {
        // Only generate a QR for a real registration code.
        registrationRepository.findByRegistrationCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found"));
        byte[] png = qrCodeService.pngFor(code, 240);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.noCache())
                .body(png);
    }
}
