package com.eventsphere.eventsphere.repository;

import com.eventsphere.eventsphere.model.EventTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EventTicketRepository extends JpaRepository<EventTicket, Integer> {

    Optional<EventTicket> findByRegistration_RegistrationId(Integer registrationId);

    Optional<EventTicket> findByTicketToken(String ticketToken);
}