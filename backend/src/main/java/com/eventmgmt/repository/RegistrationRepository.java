package com.eventmgmt.repository;

import com.eventmgmt.dto.RegistrationResponse;
import com.eventmgmt.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Spring Data JPA repository for Registration entities with joined projection queries.
 */
public interface RegistrationRepository extends JpaRepository<Registration, Integer> {

    long countByEventIdAndStatus(Integer eventId, String status);

    long countByStatus(String status);

    boolean existsByStudentIdAndEventIdAndStatus(Integer studentId, Integer eventId, String status);

    void deleteByEventId(Integer eventId);

    @Query("SELECT r.eventId, COUNT(r.id) FROM Registration r WHERE r.status = 'active' GROUP BY r.eventId")
    List<Object[]> countActiveGroupedByEvent();

    @Query("SELECT new com.eventmgmt.dto.RegistrationResponse(" +
           "r.id, r.studentId, s.name, s.email, r.eventId, e.name, r.registeredAt, r.status) " +
           "FROM Registration r " +
           "LEFT JOIN Student s ON r.studentId = s.id " +
           "LEFT JOIN Event e ON r.eventId = e.id " +
           "ORDER BY r.id DESC")
    List<RegistrationResponse> findAllWithDetails();

    @Query("SELECT new com.eventmgmt.dto.RegistrationResponse(" +
           "r.id, r.studentId, s.name, s.email, r.eventId, e.name, r.registeredAt, r.status) " +
           "FROM Registration r " +
           "LEFT JOIN Student s ON r.studentId = s.id " +
           "LEFT JOIN Event e ON r.eventId = e.id " +
           "WHERE r.eventId = :eventId " +
           "ORDER BY r.id DESC")
    List<RegistrationResponse> findByEventIdWithDetails(@Param("eventId") Integer eventId);
}
