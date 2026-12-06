package com.eventmgmt.controller;

import com.eventmgmt.dto.CapacityResponse;
import com.eventmgmt.dto.EventRequest;
import com.eventmgmt.dto.EventResponse;
import com.eventmgmt.model.Event;
import com.eventmgmt.service.EventManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller handling all /api/events endpoints.
 */
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventManagementService service;

    public EventController(EventManagementService service) {
        this.service = service;
    }

    @GetMapping({"", "/"})
    public List<EventResponse> getAllEvents() {
        return service.getAllEvents();
    }

    @GetMapping("/{id}")
    public EventResponse getEventById(@PathVariable("id") int id) {
        return service.getEventById(id);
    }

    @GetMapping("/{id}/capacity")
    public CapacityResponse getEventCapacity(@PathVariable("id") int id) {
        return service.getEventCapacity(id);
    }

    @PostMapping({"", "/"})
    public ResponseEntity<Map<String, Object>> createEvent(@RequestBody(required = false) EventRequest request) {
        Event created = service.createEvent(request);
        System.out.println("[API] POST /api/events created event ID " + created.getId() + ": " + created.getName());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("id", created.getId());
        body.put("message", "Event created successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteEvent(@PathVariable("id") int id) {
        service.deleteEvent(id);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("message", "Event deleted");
        return ResponseEntity.ok(body);
    }
}
