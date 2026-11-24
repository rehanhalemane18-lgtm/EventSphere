
package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.model.Event;
import com.eventsphere.eventsphere.repository.EventRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PublicEventController {

    private final EventRepository eventRepository;

    public PublicEventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @GetMapping("/events/{eventId}")
    public String eventDetails(
            @PathVariable Integer eventId,
            Model model) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        model.addAttribute("event", event);

        return "event-details";
    }
}
