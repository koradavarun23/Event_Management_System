package com.eventmgmt.repository;

import com.eventmgmt.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Student entities.
 */
public interface StudentRepository extends JpaRepository<Student, Integer> {

    List<Student> findAllByOrderByIdDesc();

    Optional<Student> findByEmail(String email);
}
