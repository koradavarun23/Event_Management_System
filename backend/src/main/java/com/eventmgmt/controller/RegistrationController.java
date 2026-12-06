package com.eventmgmt.controller;

import com.eventmgmt.dto.RegistrationRequest;
import com.eventmgmt.dto.RegistrationResponse;
import com.eventmgmt.model.Registration;
import com.eventmgmt.service.EventManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller handling all /api/registrations endpoints.
 */
@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final EventManagementService service;

    public RegistrationController(EventManagementService service) {
        this.service = service;
    }

    @GetMapping({"", "/"})
    public List<RegistrationResponse> getRegistrations(@RequestParam(value = "eventId", required = false) Integer eventId) {
        return service.getRegistrations(eventId);
    }

    @PostMapping({"", "/"})
    public ResponseEntity<Map<String, Object>> registerStudent(
            @RequestBody(required = false) RegistrationRequest request) {
        Registration reg = service.registerStudent(request);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("registrationId", reg.getId());
        body.put("studentId", reg.getStudentId());
        body.put("eventId", reg.getEventId());
        body.put("message", "Registration successful");
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> cancelRegistration(@PathVariable("id") int id) {
        service.cancelRegistration(id);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("message", "Registration cancelled");
        return ResponseEntity.ok(body);
    }
}
