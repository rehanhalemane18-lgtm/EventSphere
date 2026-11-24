
package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.service.VolunteerAssignmentService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class VolunteerDashboardController {

    private final VolunteerAssignmentService assignmentService;

    public VolunteerDashboardController(
            VolunteerAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping("/volunteer/dashboard")
    public String showDashboard(
            HttpSession session,
            Model model) {

        if (session.getAttribute("userRole") == null) {
            return "redirect:/login";
        }

        if (!"VOLUNTEER".equals(session.getAttribute("userRole"))) {
            return "redirect:/";
        }

        Integer volunteerId = (Integer) session.getAttribute("userId");

        model.addAttribute(
                "assignedEvents",
                assignmentService.getAssignedEvents(volunteerId)
        );

        model.addAttribute(
                "volunteerName",
                session.getAttribute("userName")
        );

        return "volunteer-dashboard";
    }
}
