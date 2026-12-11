package com.addon.eventplatform.dashboard;

import com.addon.eventplatform.dashboard.dto.EventStatsResponse;
import com.addon.eventplatform.dashboard.dto.OrgDashboardResponse;
import com.addon.eventplatform.dashboard.dto.ParticipantResponse;
import com.addon.eventplatform.event.Event;
import com.addon.eventplatform.event.EventRepository;
import com.addon.eventplatform.event.EventService;
import com.addon.eventplatform.event.EventStatus;
import com.addon.eventplatform.event.dto.EventSummaryResponse;
import com.addon.eventplatform.registration.Registration;
import com.addon.eventplatform.registration.RegistrationRepository;
import com.addon.eventplatform.ticket.TicketCategory;
import com.addon.eventplatform.ticket.TicketCategoryRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Read-only analytics for the organizer: the org-wide dashboard (Module 2) and
 * per-event management — participant list with search/filter, stats for the
 * charts, and CSV export (Module 9). Every per-event method re-checks ownership
 * through {@link EventService#getOwned} so one org can never read another's data.
 */
@Service
public class DashboardService {

    private static final DateTimeFormatter CSV_TS =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private final EventService eventService;
    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final TicketCategoryRepository ticketRepository;

    public DashboardService(EventService eventService,
                            EventRepository eventRepository,
                            RegistrationRepository registrationRepository,
                            TicketCategoryRepository ticketRepository) {
        this.eventService = eventService;
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.ticketRepository = ticketRepository;
    }

    // ----- Module 2: organization-wide dashboard -----

    @Transactional(readOnly = true)
    public OrgDashboardResponse orgDashboard(Long orgId) {
        long totalEvents = eventRepository.countByOrganizationId(orgId);
        long published = eventRepository.countByOrganizationIdAndStatus(orgId, EventStatus.PUBLISHED);
        long draft = eventRepository.countByOrganizationIdAndStatus(orgId, EventStatus.DRAFT);
        long closed = eventRepository.countByOrganizationIdAndStatus(orgId, EventStatus.CLOSED);
        long totalRegistrations = registrationRepository.countByOrgId(orgId);

        List<Event> events = eventRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId);
        Map<Long, String> nameById = new HashMap<>();
        for (Event e : events) nameById.put(e.getId(), e.getName());

        // Upcoming events: dated today or later, soonest first, top 5.
        LocalDate today = LocalDate.now();
        List<EventSummaryResponse> upcoming = events.stream()
                .filter(e -> e.getEventDate() != null && !e.getEventDate().isBefore(today))
                .sorted(Comparator.comparing(Event::getEventDate))
                .limit(5)
                .map(EventSummaryResponse::from)
                .toList();

        // Per-event registration tallies (top events by count, for the bar chart).
        List<OrgDashboardResponse.EventRegCount> byEvent = registrationRepository.countsByEventForOrg(orgId)
                .stream()
                .map(row -> new OrgDashboardResponse.EventRegCount(
                        (Long) row[0],
                        nameById.getOrDefault((Long) row[0], "—"),
                        (Long) row[1]))
                .sorted(Comparator.comparingLong(OrgDashboardResponse.EventRegCount::count).reversed())
                .limit(8)
                .toList();

        List<OrgDashboardResponse.RecentRegistration> recent =
                registrationRepository.findTop8ByEvent_Organization_IdOrderByCreatedAtDesc(orgId)
                        .stream()
                        .map(r -> new OrgDashboardResponse.RecentRegistration(
                                r.getRegistrationCode(),
                                r.getParticipantName(),
                                r.getEvent().getName(),
                                r.getCreatedAt()))
                        .toList();

        return new OrgDashboardResponse(
                totalEvents, published, draft, closed, totalRegistrations,
                upcoming, byEvent, recent);
    }

    // ----- Module 9: per-event management -----

    @Transactional(readOnly = true)
    public List<ParticipantResponse> participants(Long orgId, Long eventId, String q, Long ticketId) {
        eventService.getOwned(orgId, eventId); // ownership guard (404 otherwise)
        String query = (q == null || q.isBlank()) ? null : q.trim();
        return registrationRepository.search(eventId, query, ticketId)
                .stream().map(ParticipantResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public EventStatsResponse eventStats(Long orgId, Long eventId) {
        Event event = eventService.getOwned(orgId, eventId);
        List<Registration> regs = registrationRepository.findByEventIdOrderByCreatedAtDesc(eventId);

        long total = regs.size();
        Integer max = event.getMaxRegistrations();
        Integer seatsRemaining = max == null ? null : Math.max(0, max - (int) total);

        // Count registrations per ticket id (null key = "no ticket").
        Map<Long, Long> countByTicket = new HashMap<>();
        for (Registration r : regs) {
            Long tid = r.getTicketCategory() != null ? r.getTicketCategory().getId() : null;
            countByTicket.merge(tid, 1L, Long::sum);
        }

        List<EventStatsResponse.TicketStat> breakdown = new ArrayList<>();
        for (TicketCategory t : ticketRepository.findByEventIdOrderBySortOrderAsc(eventId)) {
            breakdown.add(new EventStatsResponse.TicketStat(
                    t.getId(), t.getName(), countByTicket.getOrDefault(t.getId(), 0L), t.getCapacity()));
        }
        long noTicket = countByTicket.getOrDefault(null, 0L);
        if (noTicket > 0) {
            breakdown.add(new EventStatsResponse.TicketStat(null, "No ticket", noTicket, null));
        }

        // Registrations grouped by calendar day, ascending (TreeMap keeps order).
        Map<LocalDate, Long> byDay = new TreeMap<>();
        for (Registration r : regs) {
            LocalDate d = r.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate();
            byDay.merge(d, 1L, Long::sum);
        }
        List<EventStatsResponse.DailyCount> daily = byDay.entrySet().stream()
                .map(e -> new EventStatsResponse.DailyCount(e.getKey(), e.getValue()))
                .toList();

        return new EventStatsResponse(
                event.getId(), event.getName(), event.getStatus(),
                total, max, seatsRemaining, breakdown, daily);
    }

    // ----- Module 9: CSV export -----

    @Transactional(readOnly = true)
    public byte[] exportCsv(Long orgId, Long eventId) {
        eventService.getOwned(orgId, eventId);
        List<Registration> regs = registrationRepository.findByEventIdOrderByCreatedAtDesc(eventId);

        // Dynamic columns: every distinct answer label, in first-seen order, so the
        // export reflects whatever custom fields the organizer built.
        Map<String, Integer> labelOrder = new LinkedHashMap<>();
        List<Map<String, String>> rows = new ArrayList<>();
        for (Registration r : regs) {
            Map<String, String> flat = new HashMap<>();
            JsonNode answers = r.getAnswers();
            if (answers != null && answers.isArray()) {
                for (JsonNode a : answers) {
                    String label = a.path("label").asText("");
                    if (label.isBlank()) continue;
                    labelOrder.putIfAbsent(label, labelOrder.size());
                    flat.put(label, valueToString(a.get("value")));
                }
            }
            rows.add(flat);
        }
        List<String> labels = new ArrayList<>(labelOrder.keySet());

        StringBuilder sb = new StringBuilder();
        sb.append('﻿'); // UTF-8 BOM so Excel opens non-ASCII correctly

        List<String> header = new ArrayList<>(List.of("Registration ID", "Ticket", "Status", "Registered At"));
        header.addAll(labels);
        writeRow(sb, header);

        for (int i = 0; i < regs.size(); i++) {
            Registration r = regs.get(i);
            Map<String, String> flat = rows.get(i);
            List<String> cells = new ArrayList<>();
            cells.add(r.getRegistrationCode());
            cells.add(r.getTicketCategory() != null ? r.getTicketCategory().getName() : "");
            cells.add(r.getStatus() != null ? r.getStatus().name() : "");
            cells.add(r.getCreatedAt() != null ? CSV_TS.format(r.getCreatedAt()) : "");
            for (String label : labels) cells.add(flat.getOrDefault(label, ""));
            writeRow(sb, cells);
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static String valueToString(JsonNode value) {
        if (value == null || value.isNull()) return "";
        if (value.isArray()) {
            List<String> parts = new ArrayList<>();
            for (JsonNode n : value) parts.add(n.asText());
            return String.join("; ", parts);
        }
        return value.asText();
    }

    private static void writeRow(StringBuilder sb, List<String> cells) {
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(escapeCsv(cells.get(i)));
        }
        sb.append("\r\n");
    }

    private static String escapeCsv(String v) {
        if (v == null) return "";
        boolean needsQuote = v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r");
        if (!needsQuote) return v;
        return '"' + v.replace("\"", "\"\"") + '"';
    }
}
