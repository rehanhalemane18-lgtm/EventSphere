package com.eventsphere.eventsphere.service;

import com.eventsphere.eventsphere.model.Attendance;
import com.eventsphere.eventsphere.model.Registration;
import com.eventsphere.eventsphere.repository.AttendanceRepository;
import com.eventsphere.eventsphere.repository.RegistrationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final RegistrationRepository registrationRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            RegistrationRepository registrationRepository) {

        this.attendanceRepository = attendanceRepository;
        this.registrationRepository = registrationRepository;
    }

    @Transactional
    public List<Attendance> getEventAttendance(Integer eventId) {

        List<Registration> registrations =
                registrationRepository.findByEventEventId(eventId);

        for (Registration registration : registrations) {

            if (!"REGISTERED".equals(registration.getStatus())) {
                continue;
            }

            boolean exists = attendanceRepository
                    .findByRegistrationRegistrationId(
                            registration.getRegistrationId()
                    ).isPresent();

            if (!exists) {
                Attendance attendance = new Attendance();
                attendance.setRegistration(registration);
                attendance.setAttendanceStatus("ABSENT");
                attendanceRepository.save(attendance);
            }
        }

        return attendanceRepository
                .findAttendanceWithStudentsByEvent(eventId)
                .stream()
                .filter(a -> "REGISTERED".equals(
                        a.getRegistration().getStatus()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Attendance> getStudentAttendance(Integer userId) {

        return attendanceRepository
                .findStudentAttendanceWithDetails(userId);
    }

    @Transactional
    public void markAttendance(Integer registrationId, String status) {

        if (!"PRESENT".equals(status) && !"ABSENT".equals(status)) {
            throw new IllegalArgumentException("Invalid attendance status.");
        }

        Registration registration = registrationRepository.findById(
                registrationId
        ).orElseThrow(() ->
                new IllegalArgumentException("Registration not found."));

        if (!"REGISTERED".equals(registration.getStatus())) {
            throw new IllegalArgumentException(
                    "Attendance can only be marked for approved registrations.");
        }

        Attendance attendance = attendanceRepository
                .findByRegistrationRegistrationId(registrationId)
                .orElseGet(Attendance::new);

        attendance.setRegistration(registration);
        attendance.setAttendanceStatus(status);
        attendance.setMarkedAt(LocalDateTime.now());

        attendanceRepository.save(attendance);
    }
}