
package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.service.EventService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/events")
public class AdminEventController {

    private final EventService eventService;

    public AdminEventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public String showEvents(
            HttpSession session,
            Model model) {

        Object userRole = session.getAttribute("userRole");

        if (userRole == null) {
            return "redirect:/login";
        }

        if (!"ADMIN".equals(userRole)) {
            return "redirect:/";
        }

        model.addAttribute(
                "events",
                eventService.getAllEvents()
        );

        return "admin-events";
    }
}
