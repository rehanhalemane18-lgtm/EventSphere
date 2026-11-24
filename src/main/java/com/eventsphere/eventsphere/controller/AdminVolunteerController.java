
package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.repository.EventRepository;
import com.eventsphere.eventsphere.service.UserService;
import com.eventsphere.eventsphere.service.VolunteerAssignmentService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminVolunteerController {

    private final UserService userService;
    private final EventRepository eventRepository;
    private final VolunteerAssignmentService assignmentService;

    public AdminVolunteerController(
            UserService userService,
            EventRepository eventRepository,
            VolunteerAssignmentService assignmentService) {

        this.userService = userService;
        this.eventRepository = eventRepository;
        this.assignmentService = assignmentService;
    }

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }

    @GetMapping("/admin/volunteers")
    public String showVolunteers(HttpSession session, Model model) {

        if (session.getAttribute("userRole") == null) {
            return "redirect:/login";
        }

        if (!isAdmin(session)) {
            return "redirect:/";
        }

        model.addAttribute("volunteers", userService.getAllVolunteers());
        model.addAttribute("events", eventRepository.findAll());
        model.addAttribute(
                "assignments",
                assignmentService.getAllAssignments()
        );

        return "admin-volunteers";
    }

    @PostMapping("/admin/volunteers/create")
    public String createVolunteer(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {
            userService.createVolunteer(name, email, password);
            return "redirect:/admin/volunteers?created";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("volunteers", userService.getAllVolunteers());
            model.addAttribute("events", eventRepository.findAll());
            model.addAttribute(
                    "assignments",
                    assignmentService.getAllAssignments()
            );
            return "admin-volunteers";
        }
    }

    @PostMapping("/admin/volunteers/assign")
    public String assignVolunteer(
            @RequestParam Integer volunteerId,
            @RequestParam Integer eventId,
            HttpSession session) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {
            assignmentService.assignVolunteer(volunteerId, eventId);
            return "redirect:/admin/volunteers?assigned";
        } catch (IllegalArgumentException exception) {
            return "redirect:/admin/volunteers?error="
                    + java.net.URLEncoder.encode(
                            exception.getMessage(),
                            java.nio.charset.StandardCharsets.UTF_8
                    );
        }
    }

    @PostMapping("/admin/volunteers/remove")
    public String removeAssignment(
            @RequestParam Integer volunteerId,
            @RequestParam Integer eventId,
            HttpSession session) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {
            assignmentService.removeAssignment(volunteerId, eventId);
            return "redirect:/admin/volunteers?removed";
        } catch (IllegalArgumentException exception) {
            return "redirect:/admin/volunteers?error="
                    + java.net.URLEncoder.encode(
                            exception.getMessage(),
                            java.nio.charset.StandardCharsets.UTF_8
                    );
        }
    }
}
