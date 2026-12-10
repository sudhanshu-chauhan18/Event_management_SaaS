package com.addon.eventplatform.ticket;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketCategoryRepository extends JpaRepository<TicketCategory, Long> {

    List<TicketCategory> findByEventIdOrderBySortOrderAsc(Long eventId);

    Optional<TicketCategory> findByIdAndEventId(Long id, Long eventId);

    long countByEventId(Long eventId);
}
