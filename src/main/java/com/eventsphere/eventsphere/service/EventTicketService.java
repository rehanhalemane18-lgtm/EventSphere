
package com.eventsphere.eventsphere.service;

import com.eventsphere.eventsphere.model.EventTicket;
import com.eventsphere.eventsphere.model.Registration;
import com.eventsphere.eventsphere.repository.EventTicketRepository;
import com.eventsphere.eventsphere.repository.RegistrationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

@Service
public class EventTicketService {

    private final EventTicketRepository ticketRepository;
    private final RegistrationRepository registrationRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public EventTicketService(
            EventTicketRepository ticketRepository,
            RegistrationRepository registrationRepository) {
        this.ticketRepository = ticketRepository;
        this.registrationRepository = registrationRepository;
    }

    @Transactional
    public EventTicket generateTicket(Integer registrationId) {

        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RuntimeException("Registration not found."));

        String status = registration.getStatus();

        if (!"REGISTERED".equalsIgnoreCase(status)) {
            throw new RuntimeException(
                    "Ticket cannot be generated for a pending or rejected registration.");
        }

        Optional<EventTicket> existingTicket =
                ticketRepository.findByRegistration_RegistrationId(registrationId);

        if (existingTicket.isPresent()) {
            return existingTicket.get();
        }

        byte[] tokenBytes = new byte[32];
        String token;

        do {
            secureRandom.nextBytes(tokenBytes);
            token = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(tokenBytes);
        } while (ticketRepository.findByTicketToken(token).isPresent());

        EventTicket ticket = new EventTicket();
        ticket.setRegistration(registration);
        ticket.setTicketToken(token);
        ticket.setTicketStatus("ACTIVE");

        return ticketRepository.save(ticket);
    }

    public Optional<EventTicket> getTicket(Integer registrationId) {
        return ticketRepository.findByRegistration_RegistrationId(registrationId);
    }

    public Optional<EventTicket> verifyTicket(String token) {
        return ticketRepository.findByTicketToken(token);
    }

    @Transactional
    public EventTicket verifyAndUseTicket(String token) {

        if (token == null || token.trim().isEmpty()) {
            throw new RuntimeException("Please provide a valid ticket token.");
        }

        EventTicket ticket = ticketRepository.findByTicketToken(token.trim())
                .orElseThrow(() -> new RuntimeException("Invalid ticket."));

        if (!"ACTIVE".equalsIgnoreCase(ticket.getTicketStatus())) {
            throw new RuntimeException("This ticket has already been used or is inactive.");
        }

        if (!"REGISTERED".equalsIgnoreCase(
                ticket.getRegistration().getStatus())) {
            throw new RuntimeException("Student registration is not approved.");
        }

        ticket.setTicketStatus("USED");
        ticket.setUsedAt(LocalDateTime.now());

        return ticketRepository.save(ticket);
    }
}
