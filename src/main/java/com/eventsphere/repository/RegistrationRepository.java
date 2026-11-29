
package com.eventsphere.eventsphere.repository;

import com.eventsphere.eventsphere.model.Registration;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegistrationRepository
        extends JpaRepository<Registration, Integer> {

    boolean existsByUserUserIdAndEventEventId(
            Integer userId,
            Integer eventId
    );

    // Load user and event together for the student dashboard.
    @EntityGraph(attributePaths = {"user", "event"})
    List<Registration> findByUserUserId(Integer userId);

    List<Registration> findByEventEventId(Integer eventId);

    List<Registration> findByStatus(String status);

    @Query("""
        SELECT r FROM Registration r
        JOIN FETCH r.user
        JOIN FETCH r.event
        WHERE r.status = 'PENDING'
        ORDER BY r.registrationDate ASC
    """)
    List<Registration> findPendingRegistrations();

    long countByEventEventIdAndStatusIn(
            Integer eventId,
            List<String> statuses
    );
}
