package com.addon.eventplatform.landing.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/** New top-to-bottom order of section ids (used by up/down buttons and drag-drop). */
public record ReorderRequest(
        @NotEmpty List<Long> sectionIds
) {
}
