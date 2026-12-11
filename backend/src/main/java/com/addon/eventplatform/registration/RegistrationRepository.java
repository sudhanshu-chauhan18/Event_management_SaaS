package com.addon.eventplatform.registration;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    List<Registration> findByEventIdOrderByCreatedAtDesc(Long eventId);

    Optional<Registration> findByRegistrationCode(String registrationCode);

    boolean existsByRegistrationCode(String registrationCode);

    long countByEventId(Long eventId);

    long countByTicketCategoryId(Long ticketCategoryId);
}
