
package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.model.Event;
import com.eventsphere.eventsphere.service.EventService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/events")
public class EventManagementController {

    private final EventService eventService;

    public EventManagementController(EventService eventService) {
        this.eventService = eventService;
    }

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }

    @GetMapping("/{eventId}/edit")
    public String showEditPage(
            @PathVariable Integer eventId,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return session.getAttribute("userRole") == null
                    ? "redirect:/login" : "redirect:/";
        }

        Event event = eventService.getEventById(eventId).orElse(null);

        if (event == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "Event not found.");
            return "redirect:/admin/events";
        }

        model.addAttribute("event", event);
        return "edit-event";
    }

    @PostMapping("/{eventId}/edit")
    public String updateEvent(
            @PathVariable Integer eventId,
            @ModelAttribute Event formEvent,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return session.getAttribute("userRole") == null
                    ? "redirect:/login" : "redirect:/";
        }

        Event existingEvent =
                eventService.getEventById(eventId).orElse(null);

        if (existingEvent == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "Event not found.");
            return "redirect:/admin/events";
        }

        if (formEvent.getEventName() == null
                || formEvent.getEventName().isBlank()
                || formEvent.getDescription() == null
                || formEvent.getVenue() == null
                || formEvent.getVenue().isBlank()
                || formEvent.getCategoryId() == null
                || formEvent.getEventDate() == null
                || formEvent.getStartTime() == null
                || formEvent.getEndTime() == null
                || formEvent.getStartTime()
                        .compareTo(formEvent.getEndTime()) >= 0) {

            model.addAttribute("error",
                    "Please enter valid event details. End time must be after start time.");
            model.addAttribute("event", formEvent);
            return "edit-event";
        }

        existingEvent.setEventName(formEvent.getEventName().trim());
        existingEvent.setDescription(formEvent.getDescription());
        existingEvent.setCategoryId(formEvent.getCategoryId());
        existingEvent.setEventDate(formEvent.getEventDate());
        existingEvent.setStartTime(formEvent.getStartTime());
        existingEvent.setEndTime(formEvent.getEndTime());
        existingEvent.setVenue(formEvent.getVenue().trim());

        eventService.saveEvent(existingEvent);

        redirectAttributes.addFlashAttribute(
                "success", "Event updated successfully!");

        return "redirect:/admin/events";
    }

    @PostMapping("/{eventId}/delete")
    public String deleteEvent(
            @PathVariable Integer eventId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return session.getAttribute("userRole") == null
                    ? "redirect:/login" : "redirect:/";
        }

        if (eventService.getEventById(eventId).isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Event not found.");
        } else {
            eventService.deleteEvent(eventId);
            redirectAttributes.addFlashAttribute(
                    "success", "Event deleted successfully!");
        }

        return "redirect:/admin/events";
    }
}
