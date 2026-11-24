
package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.repository.EventRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final EventRepository eventRepository;

    public HomeController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) Integer categoryId,
            Model model) {

        if (categoryId == null) {
            model.addAttribute(
                    "events",
                    eventRepository.findByStatus("UPCOMING")
            );
        } else {
            model.addAttribute(
                    "events",
                    eventRepository.findByCategoryIdAndStatus(
                            categoryId, "UPCOMING"
                    )
            );
        }

        model.addAttribute("selectedCategoryId", categoryId);

        return "index";
    }
}
