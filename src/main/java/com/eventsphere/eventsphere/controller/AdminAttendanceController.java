
package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.service.AttendanceService;
import com.eventsphere.eventsphere.service.EventService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminAttendanceController {

    private final AttendanceService attendanceService;
    private final EventService eventService;

    public AdminAttendanceController(
            AttendanceService attendanceService,
            EventService eventService) {

        this.attendanceService = attendanceService;
        this.eventService = eventService;
    }

    @GetMapping("/admin/attendance")
    public String showAttendance(
            @RequestParam(required = false) Integer eventId,
            HttpSession session,
            Model model) {

        if (!"ADMIN".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        model.addAttribute("events", eventService.getAllEvents());
        model.addAttribute("selectedEventId", eventId);

        if (eventId != null) {
            model.addAttribute(
                    "attendanceRecords",
                    attendanceService.getEventAttendance(eventId)
            );
        }

        return "admin-attendance";
    }

    @PostMapping("/admin/attendance/{registrationId}")
    public String updateAttendance(
            @PathVariable Integer registrationId,
            @RequestParam String status,
            @RequestParam Integer eventId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!"ADMIN".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        try {
            attendanceService.markAttendance(registrationId, status);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Attendance updated successfully!"
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/admin/attendance?eventId=" + eventId;
    }
}
