package com.addon.eventplatform.security;

import com.addon.eventplatform.organization.OrganizationRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Loads an organization by email and adapts it to Spring Security's UserDetails. */
@Service
public class OrgUserDetailsService implements UserDetailsService {

    private final OrganizationRepository organizationRepository;

    public OrgUserDetailsService(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return organizationRepository.findByEmailIgnoreCase(email)
                .map(OrgPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("No account for " + email));
    }
}
