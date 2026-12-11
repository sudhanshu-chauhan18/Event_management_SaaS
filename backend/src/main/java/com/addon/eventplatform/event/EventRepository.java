package com.addon.eventplatform.event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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

    /** Public lookup by shareable slug (used by the anonymous public page). */
    Optional<Event> findByPublicSlug(String publicSlug);

    boolean existsByPublicSlug(String publicSlug);

    long countByOrganizationId(Long organizationId);

    long countByOrganizationIdAndStatus(Long organizationId, EventStatus status);

    // ----- Admin (Module 10): platform-wide, not org-scoped -----

    List<Event> findAllByOrderByCreatedAtDesc();

    long countByStatus(EventStatus status);

    /** Event counts grouped by owning org: [orgId, count] rows. */
    @Query("select e.organization.id, count(e) from Event e group by e.organization.id")
    List<Object[]> eventCountsByOrg();
}
