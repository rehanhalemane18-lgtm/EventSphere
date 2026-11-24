
package com.eventsphere.eventsphere.repository;

import com.eventsphere.eventsphere.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Integer> {

    List<Event> findByStatus(String status);

    List<Event> findByCategoryId(Integer categoryId);

    List<Event> findByCategoryIdAndStatus(Integer categoryId, String status);

    List<Event> findByEventNameContainingIgnoreCase(String eventName);
}
