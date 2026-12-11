package com.addon.eventplatform.admin;

import com.addon.eventplatform.admin.dto.AdminEventResponse;
import com.addon.eventplatform.admin.dto.AdminOrgResponse;
import com.addon.eventplatform.admin.dto.AdminStatsResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Platform admin panel (Module 10, bonus). Every route here is restricted to
 * {@code ROLE_ADMIN} by SecurityConfig ({@code /api/admin/**}), so only the
 * seeded platform administrator can reach it.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/stats")
    public AdminStatsResponse stats() {
        return adminService.stats();
    }

    @GetMapping("/organizations")
    public List<AdminOrgResponse> organizations() {
        return adminService.organizations();
    }

    @GetMapping("/events")
    public List<AdminEventResponse> events() {
        return adminService.events();
    }

    @PostMapping("/organizations/{id}/deactivate")
    public AdminOrgResponse deactivate(@PathVariable Long id) {
        return adminService.setOrgActive(id, false);
    }

    @PostMapping("/organizations/{id}/activate")
    public AdminOrgResponse activate(@PathVariable Long id) {
        return adminService.setOrgActive(id, true);
    }

    @PostMapping("/events/{id}/takedown")
    public AdminEventResponse takedown(@PathVariable Long id) {
        return adminService.takedown(id);
    }

    @PostMapping("/events/{id}/restore")
    public AdminEventResponse restore(@PathVariable Long id) {
        return adminService.restore(id);
    }
}
