package com.addon.eventplatform.landing;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LandingPageRepository extends JpaRepository<LandingPage, Long> {

    Optional<LandingPage> findByEventId(Long eventId);
}
