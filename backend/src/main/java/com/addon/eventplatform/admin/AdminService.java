package com.addon.eventplatform.admin;

import com.addon.eventplatform.admin.dto.AdminEventResponse;
import com.addon.eventplatform.admin.dto.AdminOrgResponse;
import com.addon.eventplatform.admin.dto.AdminStatsResponse;
import com.addon.eventplatform.common.exception.ApiException;
import com.addon.eventplatform.common.exception.ResourceNotFoundException;
import com.addon.eventplatform.event.Event;
import com.addon.eventplatform.event.EventRepository;
import com.addon.eventplatform.event.EventStatus;
import com.addon.eventplatform.organization.Organization;
import com.addon.eventplatform.organization.OrganizationRepository;
import com.addon.eventplatform.organization.Role;
import com.addon.eventplatform.registration.RegistrationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Platform-administration logic (Module 10, bonus). Unlike every other service,
 * these operations are deliberately NOT scoped to one organization — the admin
 * sees and moderates the whole platform. Access is gated by {@code ROLE_ADMIN}
 * in SecurityConfig ({@code /api/admin/**}).
 */
@Service
public class AdminService {

    private final OrganizationRepository organizationRepository;
    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;

    public AdminService(OrganizationRepository organizationRepository,
                        EventRepository eventRepository,
                        RegistrationRepository registrationRepository) {
        this.organizationRepository = organizationRepository;
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
    }

    @Transactional(readOnly = true)
    public AdminStatsResponse stats() {
        long totalOrgs = organizationRepository.count();
        long activeOrgs = organizationRepository.findAll().stream().filter(Organization::isActive).count();
        long totalEvents = eventRepository.count();
        long published = eventRepository.countByStatus(EventStatus.PUBLISHED);
        long takenDown = eventRepository.countByStatus(EventStatus.TAKEN_DOWN);
        long totalRegistrations = registrationRepository.count();
        return new AdminStatsResponse(totalOrgs, activeOrgs, totalEvents, published, takenDown, totalRegistrations);
    }

    @Transactional(readOnly = true)
    public List<AdminOrgResponse> organizations() {
        Map<Long, Long> eventsByOrg = toCountMap(eventRepository.eventCountsByOrg());
        Map<Long, Long> regsByOrg = toCountMap(registrationRepository.countsByAllOrgs());

        return organizationRepository.findAll().stream()
                .map(o -> new AdminOrgResponse(
                        o.getId(), o.getName(), o.getEmail(), o.getPhone(),
                        o.getRole().name(), o.isActive(),
                        eventsByOrg.getOrDefault(o.getId(), 0L),
                        regsByOrg.getOrDefault(o.getId(), 0L),
                        o.getCreatedAt()))
                .sorted((a, b) -> b.createdAt().compareTo(a.createdAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminEventResponse> events() {
        Map<Long, Long> regsByEvent = toCountMap(registrationRepository.countsByAllEvents());

        return eventRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(e -> new AdminEventResponse(
                        e.getId(), e.getName(),
                        e.getOrganization().getId(), e.getOrganization().getName(),
                        e.getStatus(), e.getMode(), e.getEventDate(), e.getPublicSlug(),
                        regsByEvent.getOrDefault(e.getId(), 0L),
                        e.getCreatedAt()))
                .toList();
    }

    /** Activate / deactivate an org account. Admin accounts can't be toggled. */
    @Transactional
    public AdminOrgResponse setOrgActive(Long orgId, boolean active) {
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        if (org.getRole() == Role.ADMIN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Admin accounts cannot be deactivated");
        }
        org.setActive(active);
        organizationRepository.save(org);
        return new AdminOrgResponse(
                org.getId(), org.getName(), org.getEmail(), org.getPhone(),
                org.getRole().name(), org.isActive(),
                eventRepository.countByOrganizationId(org.getId()),
                0L, org.getCreatedAt());
    }

    /** Take an event off the public site (Module 10 moderation). */
    @Transactional
    public AdminEventResponse takedown(Long eventId) {
        return changeStatus(eventId, EventStatus.TAKEN_DOWN);
    }

    /** Restore a taken-down event to draft so its org can review and re-publish. */
    @Transactional
    public AdminEventResponse restore(Long eventId) {
        return changeStatus(eventId, EventStatus.DRAFT);
    }

    private AdminEventResponse changeStatus(Long eventId, EventStatus status) {
        Event e = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        e.setStatus(status);
        eventRepository.save(e);
        return new AdminEventResponse(
                e.getId(), e.getName(),
                e.getOrganization().getId(), e.getOrganization().getName(),
                e.getStatus(), e.getMode(), e.getEventDate(), e.getPublicSlug(),
                registrationRepository.countByEventId(e.getId()),
                e.getCreatedAt());
    }

    private static Map<Long, Long> toCountMap(List<Object[]> rows) {
        Map<Long, Long> map = new HashMap<>();
        for (Object[] row : rows) map.put((Long) row[0], (Long) row[1]);
        return map;
    }
}
