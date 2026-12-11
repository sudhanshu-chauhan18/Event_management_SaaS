package com.addon.eventplatform.ticket;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TicketCategoryRepository extends JpaRepository<TicketCategory, Long> {

    List<TicketCategory> findByEventIdOrderBySortOrderAsc(Long eventId);

    Optional<TicketCategory> findByIdAndEventId(Long id, Long eventId);

    long countByEventId(Long eventId);

    /**
     * Atomically claim one seat: increments {@code sold} only if capacity allows
     * (unlimited, or still below capacity). Returns the number of rows updated —
     * 1 when a seat was claimed, 0 when sold out. Doing the check and increment in
     * one UPDATE avoids an oversell race between concurrent registrations.
     */
    @Modifying
    @Query("update TicketCategory t set t.sold = t.sold + 1 "
            + "where t.id = :id and (t.capacity is null or t.sold < t.capacity)")
    int claimSeat(@Param("id") Long id);
}
