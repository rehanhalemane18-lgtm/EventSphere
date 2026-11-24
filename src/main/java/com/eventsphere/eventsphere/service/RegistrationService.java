
package com.eventsphere.eventsphere.service;

import com.eventsphere.eventsphere.model.Event;
import com.eventsphere.eventsphere.model.Registration;
import com.eventsphere.eventsphere.model.User;
import com.eventsphere.eventsphere.repository.EventRepository;
import com.eventsphere.eventsphere.repository.RegistrationRepository;
import com.eventsphere.eventsphere.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final EventTicketService eventTicketService;

    public RegistrationService(
            RegistrationRepository registrationRepository,
            UserRepository userRepository,
            EventRepository eventRepository,
            EventTicketService eventTicketService) {

        this.registrationRepository = registrationRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.eventTicketService = eventTicketService;
    }

    @Transactional
    public Registration registerStudent(Integer userId, Integer eventId) {

        if (registrationRepository
                .existsByUserUserIdAndEventEventId(userId, eventId)) {
            throw new IllegalArgumentException(
                    "You have already registered for this event.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found."));

        if (!"STUDENT".equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "Only students can register for events.");
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Event not found."));

        if (event.getAvailableSeats() == null
                || event.getAvailableSeats() <= 0) {
            throw new IllegalArgumentException(
                    "Sorry, this event is fully booked.");
        }

        Registration registration = new Registration();
        registration.setUser(user);
        registration.setEvent(event);

        if ("OPEN".equals(event.getRegistrationMode())) {
            registration.setStatus("REGISTERED");

        } else if ("APPROVAL_REQUIRED".equals(
                event.getRegistrationMode())) {
            registration.setStatus("PENDING");

        } else {
            throw new IllegalArgumentException(
                    "Invalid event registration mode.");
        }

        event.setAvailableSeats(event.getAvailableSeats() - 1);
        eventRepository.save(event);

        Registration savedRegistration =
                registrationRepository.save(registration);

        // Generate ticket immediately for OPEN registrations.
        if ("REGISTERED".equals(savedRegistration.getStatus())) {
            eventTicketService.generateTicket(
                    savedRegistration.getRegistrationId());
        }

        return savedRegistration;
    }

    @Transactional(readOnly = true)
    public List<Registration> getStudentRegistrations(Integer userId) {
        return registrationRepository.findByUserUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Registration> getPendingRegistrations() {
        return registrationRepository.findPendingRegistrations();
    }

    @Transactional
    public void approveRegistration(Integer registrationId) {

        Registration registration = registrationRepository.findById(
                registrationId
        ).orElseThrow(() ->
                new IllegalArgumentException("Registration not found."));

        if (!"PENDING".equals(registration.getStatus())) {
            throw new IllegalArgumentException(
                    "Only pending registrations can be approved.");
        }

        registration.setStatus("REGISTERED");
        registrationRepository.save(registration);

        // Generate ticket after successful approval.
        eventTicketService.generateTicket(registrationId);
    }

    @Transactional
    public void rejectRegistration(Integer registrationId) {

        Registration registration = registrationRepository.findById(
                registrationId
        ).orElseThrow(() ->
                new IllegalArgumentException("Registration not found."));

        if (!"PENDING".equals(registration.getStatus())) {
            throw new IllegalArgumentException(
                    "Only pending registrations can be rejected.");
        }

        Event event = registration.getEvent();

        registration.setStatus("REJECTED");
        registrationRepository.save(registration);

        if (event.getAvailableSeats() != null
                && event.getTotalSeats() != null
                && event.getAvailableSeats() < event.getTotalSeats()) {

            event.setAvailableSeats(event.getAvailableSeats() + 1);
            eventRepository.save(event);
        }
    }
}
