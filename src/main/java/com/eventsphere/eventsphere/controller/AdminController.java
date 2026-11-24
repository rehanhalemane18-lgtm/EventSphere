
package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.service.AdminStatsService;
import com.eventsphere.eventsphere.service.RegistrationService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    private final AdminStatsService adminStatsService;
    private final RegistrationService registrationService;

    public AdminController(
            AdminStatsService adminStatsService,
            RegistrationService registrationService) {

        this.adminStatsService = adminStatsService;
        this.registrationService = registrationService;
    }

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }

    @GetMapping("/admin/dashboard")
    public String showAdminDashboard(
            HttpSession session,
            Model model) {

        if (session.getAttribute("userRole") == null) {
            return "redirect:/login";
        }

        if (!isAdmin(session)) {
            return "redirect:/";
        }

        model.addAttribute(
                "totalEvents",
                adminStatsService.getTotalEvents()
        );

        model.addAttribute(
                "totalStudents",
                adminStatsService.getTotalStudents()
        );

        model.addAttribute(
                "totalRegistrations",
                adminStatsService.getTotalRegistrations()
        );

        model.addAttribute(
                "totalVolunteers",
                adminStatsService.getTotalVolunteers()
        );

        return "admin-dashboard";
    }

    @GetMapping("/admin/registrations/pending")
    public String showPendingRegistrations(
            HttpSession session,
            Model model) {

        if (session.getAttribute("userRole") == null) {
            return "redirect:/login";
        }

        if (!isAdmin(session)) {
            return "redirect:/";
        }

        model.addAttribute(
                "pendingRegistrations",
                registrationService.getPendingRegistrations()
        );

        return "admin-pending-registrations";
    }
}
