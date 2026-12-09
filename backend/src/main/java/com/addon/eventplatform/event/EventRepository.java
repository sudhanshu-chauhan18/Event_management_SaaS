package com.addon.eventplatform.event;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * All read methods are scoped by organizationId so one org can never load
 * another org's events (server-side access control at the data layer).
 */
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId);

    /** Ownership-safe single fetch: returns empty if the event belongs to another org. */
    Optional<Event> findByIdAndOrganizationId(Long id, Long organizationId);

    long countByOrganizationId(Long organizationId);

    long countByOrganizationIdAndStatus(Long organizationId, EventStatus status);
}
