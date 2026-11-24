
package com.eventsphere.eventsphere.service;

import com.eventsphere.eventsphere.model.Event;
import com.eventsphere.eventsphere.model.User;
import com.eventsphere.eventsphere.model.VolunteerAssignment;
import com.eventsphere.eventsphere.repository.EventRepository;
import com.eventsphere.eventsphere.repository.UserRepository;
import com.eventsphere.eventsphere.repository.VolunteerAssignmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VolunteerAssignmentService {

    private final VolunteerAssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    public VolunteerAssignmentService(
            VolunteerAssignmentRepository assignmentRepository,
            UserRepository userRepository,
            EventRepository eventRepository) {

        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
    }

    public List<VolunteerAssignment> getAllAssignments() {
        return assignmentRepository.findAllWithDetails();
    }

    public List<VolunteerAssignment> getAssignedEvents(Integer volunteerId) {
        return assignmentRepository.findAssignedEvents(volunteerId);
    }

    @Transactional
    public void assignVolunteer(Integer volunteerId, Integer eventId) {

        User volunteer = userRepository.findById(volunteerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Volunteer not found."));

        if (!"VOLUNTEER".equals(volunteer.getRole())) {
            throw new IllegalArgumentException(
                    "Selected user is not a volunteer."
            );
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Event not found."));

        if (assignmentRepository
                .existsByVolunteer_UserIdAndEvent_EventId(
                        volunteerId, eventId)) {
            throw new IllegalArgumentException(
                    "This volunteer is already assigned to this event."
            );
        }

        VolunteerAssignment assignment = new VolunteerAssignment();
        assignment.setVolunteer(volunteer);
        assignment.setEvent(event);

        assignmentRepository.save(assignment);
    }

    @Transactional
    public void removeAssignment(Integer volunteerId, Integer eventId) {

        VolunteerAssignment assignment = assignmentRepository
                .findByVolunteer_UserIdAndEvent_EventId(
                        volunteerId, eventId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Assignment not found."));

        assignmentRepository.delete(assignment);
    }
}
