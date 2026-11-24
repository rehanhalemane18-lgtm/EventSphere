
package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.model.EventTicket;
import com.eventsphere.eventsphere.model.Registration;
import com.eventsphere.eventsphere.service.EventService;
import com.eventsphere.eventsphere.service.RegistrationService;
import com.eventsphere.eventsphere.service.AttendanceService;
import com.eventsphere.eventsphere.service.EventTicketService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class StudentDashboardController {

    private final EventService eventService;
    private final RegistrationService registrationService;
    private final AttendanceService attendanceService;
    private final EventTicketService eventTicketService;

    public StudentDashboardController(
            EventService eventService,
            RegistrationService registrationService,
            AttendanceService attendanceService,
            EventTicketService eventTicketService) {

        this.eventService = eventService;
        this.registrationService = registrationService;
        this.attendanceService = attendanceService;
        this.eventTicketService = eventTicketService;
    }

    @GetMapping("/student/dashboard")
    public String showStudentDashboard(
            HttpSession session,
            Model model) {

        Object userRole = session.getAttribute("userRole");

        if (userRole == null) {
            return "redirect:/login";
        }

        if (!"STUDENT".equals(userRole)) {
            return "redirect:/";
        }

        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        model.addAttribute("studentName",
                session.getAttribute("userName"));

        model.addAttribute("events",
                eventService.getAllEvents());

        List<Registration> registrations =
                registrationService.getStudentRegistrations(userId);

        // Create tickets for confirmed registrations that do not
        // already have a ticket. This also handles older registrations.
        Map<Integer, EventTicket> ticketsByRegistrationId =
                new LinkedHashMap<>();

        for (Registration registration : registrations) {

            if ("REGISTERED".equalsIgnoreCase(registration.getStatus())) {

                EventTicket ticket = eventTicketService.generateTicket(
                        registration.getRegistrationId());

                ticketsByRegistrationId.put(
                        registration.getRegistrationId(),
                        ticket);
            }
        }

        model.addAttribute("myRegistrations", registrations);

        model.addAttribute("ticketsByRegistrationId",
                ticketsByRegistrationId);

        model.addAttribute("studentAttendance",
                attendanceService.getStudentAttendance(userId));

        return "student-dashboard";
    }

    @PostMapping("/student/register/{eventId}")
    public String registerForEvent(
            @PathVariable Integer eventId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Object userRole = session.getAttribute("userRole");

        if (userRole == null) {
            return "redirect:/login";
        }

        if (!"STUDENT".equals(userRole)) {
            return "redirect:/";
        }

        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        try {
            registrationService.registerStudent(userId, eventId);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Your event registration was successful!");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/student/dashboard";
    }
}
