package com.addon.eventplatform.landing;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LandingSectionRepository extends JpaRepository<LandingSection, Long> {

    Optional<LandingSection> findByIdAndLandingPageId(Long id, Long landingPageId);
}
