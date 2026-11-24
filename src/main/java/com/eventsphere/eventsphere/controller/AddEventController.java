
package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.model.Event;
import com.eventsphere.eventsphere.service.EventService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/events")
public class AddEventController {

    private final EventService eventService;

    public AddEventController(EventService eventService) {
        this.eventService = eventService;
    }

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }

    @GetMapping("/add")
    public String showAddEventPage(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return session.getAttribute("userRole") == null
                    ? "redirect:/login"
                    : "redirect:/";
        }

        Event event = new Event();
        event.setRegistrationMode("OPEN");

        model.addAttribute("event", event);

        return "add-event";
    }

    @PostMapping("/add")
    public String saveEvent(
            @ModelAttribute Event event,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return session.getAttribute("userRole") == null
                    ? "redirect:/login"
                    : "redirect:/";
        }

        boolean validRegistrationMode =
                "OPEN".equals(event.getRegistrationMode())
                || "APPROVAL_REQUIRED".equals(event.getRegistrationMode());

        if (event.getEventDate() == null
                || event.getStartTime() == null
                || event.getEndTime() == null
                || event.getStartTime().compareTo(event.getEndTime()) >= 0
                || event.getTotalSeats() == null
                || event.getTotalSeats() <= 0
                || event.getEventName() == null
                || event.getEventName().isBlank()
                || event.getVenue() == null
                || event.getVenue().isBlank()
                || event.getCategoryId() == null
                || event.getCategoryId() < 1
                || event.getCategoryId() > 5
                || !validRegistrationMode) {

            model.addAttribute(
                    "error",
                    "Please enter valid event details, including a valid registration mode. End time must be after start time."
            );

            model.addAttribute("event", event);

            return "add-event";
        }

        event.setEventName(event.getEventName().trim());
        event.setVenue(event.getVenue().trim());
        event.setAvailableSeats(event.getTotalSeats());
        event.setStatus("UPCOMING");

        eventService.saveEvent(event);

        redirectAttributes.addFlashAttribute(
                "success",
                "Event created successfully!"
        );

        return "redirect:/admin/events";
    }
}
