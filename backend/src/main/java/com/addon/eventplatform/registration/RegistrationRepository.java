package com.addon.eventplatform.registration;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    List<Registration> findByEventIdOrderByCreatedAtDesc(Long eventId);

    Optional<Registration> findByRegistrationCode(String registrationCode);

    /**
     * Like {@link #findByRegistrationCode} but eagerly fetches the event and ticket
     * category, so the confirmation DTO can be built outside an open session
     * (open-in-view is disabled). Without the fetch-join, reading those lazy
     * associations in the controller throws LazyInitializationException.
     */
    @Query("select r from Registration r "
            + "left join fetch r.event left join fetch r.ticketCategory "
            + "where r.registrationCode = :code")
    Optional<Registration> findByRegistrationCodeWithRefs(@Param("code") String code);

    boolean existsByRegistrationCode(String registrationCode);

    long countByEventId(Long eventId);

    long countByTicketCategoryId(Long ticketCategoryId);

    /**
     * Participant search/filter for the event management dashboard (Module 9).
     * {@code q} matches name / email / registration code (case-insensitive);
     * {@code ticketId} filters by ticket category. Either may be null (no filter).
     */
    @Query("""
            select r from Registration r
            where r.event.id = :eventId
              and (:q is null
                   or lower(r.participantName) like lower(concat('%', :q, '%'))
                   or lower(r.participantEmail) like lower(concat('%', :q, '%'))
                   or lower(r.registrationCode) like lower(concat('%', :q, '%')))
              and (:ticketId is null or r.ticketCategory.id = :ticketId)
            order by r.createdAt desc
            """)
    List<Registration> search(@Param("eventId") Long eventId,
                              @Param("q") String q,
                              @Param("ticketId") Long ticketId);

    /** Total registrations across every event owned by one organization (Module 2). */
    @Query("select count(r) from Registration r where r.event.organization.id = :orgId")
    long countByOrgId(@Param("orgId") Long orgId);

    /** Per-event registration counts for one org: [eventId, count] rows. */
    @Query("select r.event.id, count(r) from Registration r "
            + "where r.event.organization.id = :orgId group by r.event.id")
    List<Object[]> countsByEventForOrg(@Param("orgId") Long orgId);

    /** Most recent registrations across the org's events, for the dashboard feed. */
    List<Registration> findTop8ByEvent_Organization_IdOrderByCreatedAtDesc(Long orgId);

    // ----- Admin (Module 10): platform-wide -----

    /** Registration counts grouped by event across the whole platform: [eventId, count]. */
    @Query("select r.event.id, count(r) from Registration r group by r.event.id")
    List<Object[]> countsByAllEvents();

    /** Registration counts grouped by owning org across the platform: [orgId, count]. */
    @Query("select r.event.organization.id, count(r) from Registration r group by r.event.organization.id")
    List<Object[]> countsByAllOrgs();
}
