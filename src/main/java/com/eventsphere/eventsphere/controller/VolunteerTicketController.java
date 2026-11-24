package com.eventsphere.eventsphere.controller;

import com.eventsphere.eventsphere.model.EventTicket;
import com.eventsphere.eventsphere.service.EventTicketService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class VolunteerTicketController {

    private final EventTicketService ticketService;

    public VolunteerTicketController(EventTicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/volunteer/scanner")
    public String showScanner(HttpSession session) {

        if (!"VOLUNTEER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        return "volunteer-scanner";
    }

    @PostMapping("/volunteer/verify-ticket")
    public String verifyTicket(
            @RequestParam String token,
            HttpSession session,
            Model model) {

        if (!"VOLUNTEER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        try {
            EventTicket ticket = ticketService.verifyAndUseTicket(token);

            model.addAttribute("success", "Ticket verified successfully!");
            model.addAttribute("studentName",
                    ticket.getRegistration().getUser().getName());
            model.addAttribute("eventName",
                    ticket.getRegistration().getEvent().getEventName());
            model.addAttribute("ticketStatus", ticket.getTicketStatus());

        } catch (RuntimeException exception) {
            model.addAttribute("error", exception.getMessage());
        }

        return "volunteer-scanner";
    }
}