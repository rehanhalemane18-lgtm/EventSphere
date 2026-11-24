
package com.eventsphere.eventsphere.service;

import com.eventsphere.eventsphere.model.Event;
import com.eventsphere.eventsphere.repository.EventRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public Optional<Event> getEventById(Integer eventId) {
        return eventRepository.findById(eventId);
    }

    public List<Event> getEventsByStatus(String status) {
        return eventRepository.findByStatus(status);
    }

    public List<Event> getEventsByCategory(Integer categoryId) {
        return eventRepository.findByCategoryId(categoryId);
    }

    public List<Event> searchEvents(String eventName) {
        return eventRepository.findByEventNameContainingIgnoreCase(eventName);
    }

    public Event saveEvent(Event event) {
        return eventRepository.save(event);
    }

    public void deleteEvent(Integer eventId) {
        eventRepository.deleteById(eventId);
    }
}
