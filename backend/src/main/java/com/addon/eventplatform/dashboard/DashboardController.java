package com.addon.eventplatform.dashboard;

import com.addon.eventplatform.dashboard.dto.EventStatsResponse;
import com.addon.eventplatform.dashboard.dto.OrgDashboardResponse;
import com.addon.eventplatform.dashboard.dto.ParticipantResponse;
import com.addon.eventplatform.security.OrgPrincipal;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Organizer analytics endpoints (authenticated). The org is always taken from the
 * JWT principal and every per-event call is ownership-checked in the service.
 */
@RestController
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /** Module 2 — organization-wide dashboard. */
    @GetMapping("/api/dashboard")
    public OrgDashboardResponse dashboard(@AuthenticationPrincipal OrgPrincipal me) {
        return dashboardService.orgDashboard(me.getId());
    }

    /** Module 9 — participant list for one event, with optional search/filter. */
    @GetMapping("/api/events/{eventId}/registrations")
    public List<ParticipantResponse> participants(@AuthenticationPrincipal OrgPrincipal me,
                                                  @PathVariable Long eventId,
                                                  @RequestParam(required = false) String q,
                                                  @RequestParam(required = false) Long ticketId) {
        return dashboardService.participants(me.getId(), eventId, q, ticketId);
    }

    /** Module 9 — per-event stats for the charts. */
    @GetMapping("/api/events/{eventId}/stats")
    public EventStatsResponse stats(@AuthenticationPrincipal OrgPrincipal me,
                                    @PathVariable Long eventId) {
        return dashboardService.eventStats(me.getId(), eventId);
    }

    /** Module 9 — CSV export of all participants for one event. */
    @GetMapping("/api/events/{eventId}/registrations/export")
    public ResponseEntity<byte[]> export(@AuthenticationPrincipal OrgPrincipal me,
                                         @PathVariable Long eventId) {
        byte[] csv = dashboardService.exportCsv(me.getId(), eventId);
        String filename = "participants-event-" + eventId + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }
}
