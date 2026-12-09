package com.addon.eventplatform.event;

/**
 * Lifecycle of an event (publishing is fully handled in Phase 7):
 *  DRAFT      - being built, not publicly visible.
 *  PUBLISHED  - live at its public URL, accepting registrations.
 *  CLOSED     - public page visible but registrations closed.
 *  CANCELLED  - called off.
 *  TAKEN_DOWN - removed by the platform admin (Module 10).
 */
public enum EventStatus {
    DRAFT,
    PUBLISHED,
    CLOSED,
    CANCELLED,
    TAKEN_DOWN
}
