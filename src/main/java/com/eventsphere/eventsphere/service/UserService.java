
package com.eventsphere.eventsphere.service;

import com.eventsphere.eventsphere.model.User;
import com.eventsphere.eventsphere.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email.trim().toLowerCase());
    }

    public User registerStudent(String name, String email, String rawPassword) {

        String cleanEmail = email.trim().toLowerCase();

        if (userRepository.existsByEmail(cleanEmail)) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        User user = new User();
        user.setName(name.trim());
        user.setEmail(cleanEmail);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole("STUDENT");

        return userRepository.save(user);
    }

    public User createVolunteer(String name, String email, String rawPassword) {

        String cleanName = name.trim();
        String cleanEmail = email.trim().toLowerCase();

        if (cleanName.isEmpty() || cleanEmail.isEmpty() || rawPassword.isBlank()) {
            throw new IllegalArgumentException("All volunteer fields are required.");
        }

        if (rawPassword.length() < 6) {
            throw new IllegalArgumentException("Password must contain at least 6 characters.");
        }

        if (userRepository.existsByEmail(cleanEmail)) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        User volunteer = new User();
        volunteer.setName(cleanName);
        volunteer.setEmail(cleanEmail);
        volunteer.setPassword(passwordEncoder.encode(rawPassword));
        volunteer.setRole("VOLUNTEER");

        return userRepository.save(volunteer);
    }

    public List<User> getAllVolunteers() {
        return userRepository.findAll()
                .stream()
                .filter(user -> "VOLUNTEER".equals(user.getRole()))
                .toList();
    }

    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
