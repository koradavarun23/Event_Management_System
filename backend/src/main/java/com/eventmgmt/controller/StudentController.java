package com.eventmgmt.controller;

import com.eventmgmt.dto.StudentRequest;
import com.eventmgmt.model.Student;
import com.eventmgmt.service.EventManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller handling all /api/students endpoints.
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final EventManagementService service;

    public StudentController(EventManagementService service) {
        this.service = service;
    }

    @GetMapping({"", "/"})
    public List<Student> getAllStudents() {
        return service.getAllStudents();
    }

    @PostMapping({"", "/"})
    public ResponseEntity<Map<String, Object>> createStudent(@RequestBody(required = false) StudentRequest request) {
        Student created = service.createStudent(request);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("id", created.getId());
        body.put("message", "Student added successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }
}
