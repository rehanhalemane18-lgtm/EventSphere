
package com.eventsphere.eventsphere.repository;

import com.eventsphere.eventsphere.model.VolunteerAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VolunteerAssignmentRepository
        extends JpaRepository<VolunteerAssignment, Integer> {

    @Query("""
        SELECT a FROM VolunteerAssignment a
        JOIN FETCH a.volunteer
        JOIN FETCH a.event
        ORDER BY a.assignedAt DESC
    """)
    List<VolunteerAssignment> findAllWithDetails();

    @Query("""
        SELECT a FROM VolunteerAssignment a
        JOIN FETCH a.event
        WHERE a.volunteer.userId = :volunteerId
        ORDER BY a.event.eventDate ASC
    """)
    List<VolunteerAssignment> findAssignedEvents(
            @Param("volunteerId") Integer volunteerId
    );

    boolean existsByVolunteer_UserIdAndEvent_EventId(
            Integer volunteerId,
            Integer eventId
    );

    Optional<VolunteerAssignment>
    findByVolunteer_UserIdAndEvent_EventId(
            Integer volunteerId,
            Integer eventId
    );
}
