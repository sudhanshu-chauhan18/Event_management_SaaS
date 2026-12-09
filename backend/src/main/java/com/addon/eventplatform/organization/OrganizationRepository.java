package com.addon.eventplatform.organization;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    Optional<Organization> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
