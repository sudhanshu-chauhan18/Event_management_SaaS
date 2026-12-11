package com.addon.eventplatform.event.dto;

import com.addon.eventplatform.event.EventMode;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Create / update payload for an event's textual details (JSON). Media (banner,
 * logo) is uploaded through dedicated multipart endpoints, not here.
 * Dates use "yyyy-MM-dd", times use "HH:mm".
 */
public record EventRequest(
        @NotBlank(message = "Event name is required")
        @Size(max = 200)
        String name,

        String description,

        @Size(max = 100)
        String category,

        LocalDate eventDate,
        LocalTime startTime,
        LocalTime endTime,

        @NotNull(message = "Mode (ONLINE/OFFLINE) is required")
        EventMode mode,

        @Size(max = 300) String venue,
        @Size(max = 500) String onlineUrl,

        @Size(max = 150) String organizerName,
        @Email(message = "Organizer email must be valid") String organizerEmail,
        @Size(max = 30) String organizerPhone,

        @Email(message = "Contact email must be valid") String contactEmail,
        @Size(max = 30) String contactPhone,

        @Size(max = 500) String promoVideoUrl,

        // Registration window & cap (Module 6)
        LocalDate registrationStart,
        LocalDate registrationEnd,
        @Min(value = 1, message = "Max registrations must be at least 1") Integer maxRegistrations
) {
}
