package com.eventmgmt.repository;

import com.eventmgmt.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for Event entities.
 */
public interface EventRepository extends JpaRepository<Event, Integer> {

    List<Event> findAllByOrderByIdDesc();

    List<Event> findTop5ByOrderByIdDesc();
}
