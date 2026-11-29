package com.eventsphere.eventsphere.repository;

import com.eventsphere.eventsphere.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {

    Optional<Attendance> findByRegistrationRegistrationId(Integer registrationId);

    List<Attendance> findByRegistrationEventEventId(Integer eventId);

    List<Attendance> findByRegistrationUserUserId(Integer userId);

    @Query("""
        SELECT a FROM Attendance a
        JOIN FETCH a.registration r
        JOIN FETCH r.user
        JOIN FETCH r.event
        WHERE r.event.eventId = :eventId
        ORDER BY r.registrationDate ASC
    """)
    List<Attendance> findAttendanceWithStudentsByEvent(
            @Param("eventId") Integer eventId
    );

    @Query("""
        SELECT a FROM Attendance a
        JOIN FETCH a.registration r
        JOIN FETCH r.event
        WHERE r.user.userId = :userId
        ORDER BY a.markedAt DESC
    """)
    List<Attendance> findStudentAttendanceWithDetails(
            @Param("userId") Integer userId
    );
}