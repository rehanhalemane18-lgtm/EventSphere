
package com.eventsphere.eventsphere.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class AdminStatsService {

    private final JdbcTemplate jdbcTemplate;

    public AdminStatsService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long getTotalEvents() {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM events", Long.class);
    }

    public long getTotalStudents() {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE role = 'STUDENT'",
                Long.class);
    }

    public long getTotalRegistrations() {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM registrations", Long.class);
    }

    public long getTotalVolunteers() {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE role = 'VOLUNTEER'",
                Long.class);
    }
}
