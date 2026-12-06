package com.eventmgmt.service;

import com.eventmgmt.dto.CapacityResponse;
import com.eventmgmt.dto.DashboardResponse;
import com.eventmgmt.dto.EventRequest;
import com.eventmgmt.dto.EventResponse;
import com.eventmgmt.dto.RegistrationRequest;
import com.eventmgmt.dto.RegistrationResponse;
import com.eventmgmt.dto.StudentRequest;
import com.eventmgmt.exception.ApiException;
import com.eventmgmt.model.Event;
import com.eventmgmt.model.Registration;
import com.eventmgmt.model.Student;
import com.eventmgmt.repository.EventRepository;
import com.eventmgmt.repository.RegistrationRepository;
import com.eventmgmt.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Core business logic for events, students, registrations, capacity tracking, and dashboard metrics.
 */
@Service
public class EventManagementService {

    private static final String STATUS_ACTIVE = "active";
    private static final String STATUS_CANCELLED = "cancelled";

    private final EventRepository eventRepository;
    private final StudentRepository studentRepository;
    private final RegistrationRepository registrationRepository;

    public EventManagementService(
            EventRepository eventRepository,
            StudentRepository studentRepository,
            RegistrationRepository registrationRepository) {
        this.eventRepository = eventRepository;
        this.studentRepository = studentRepository;
        this.registrationRepository = registrationRepository;
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    // -----------------------------------------------------------------------
    // Events
    // -----------------------------------------------------------------------

    public List<EventResponse> getAllEvents() {
        Map<Integer, Long> activeCounts = new HashMap<>();
        for (Object[] row : registrationRepository.countActiveGroupedByEvent()) {
            Integer eventId = (Integer) row[0];
            Long count = (Long) row[1];
            activeCounts.put(eventId, count);
        }

        return eventRepository.findAllByOrderByIdDesc().stream()
                .map(e -> EventResponse.from(e, activeCounts.getOrDefault(e.getId(), 0L)))
                .toList();
    }

    public EventResponse getEventById(int id) {
        Event event = findEventOrThrow(id);
        long count = registrationRepository.countByEventIdAndStatus(id, STATUS_ACTIVE);
        return EventResponse.from(event, count);
    }

    public CapacityResponse getEventCapacity(int id) {
        Event event = findEventOrThrow(id);
        long registered = registrationRepository.countByEventIdAndStatus(id, STATUS_ACTIVE);
        return new CapacityResponse(event.getId(), event.getName(), event.getCapacity(), registered);
    }

    @Transactional
    public Event createEvent(EventRequest req) {
        if (req == null || req.getName() == null || req.getName().trim().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "'name' is required");
        }

        String name = req.getName().trim();
        String date = (req.getDate() != null && !req.getDate().trim().isEmpty())
                ? req.getDate().trim()
                : LocalDate.now().plusDays(7).toString();
        String venue = (req.getVenue() != null && !req.getVenue().trim().isEmpty())
                ? req.getVenue().trim()
                : "Main Auditorium";
        int capacity = (req.getCapacity() != null && req.getCapacity() > 0)
                ? req.getCapacity()
                : 100;

        Event event = new Event();
        event.setName(name);
        event.setDate(date);
        event.setVenue(venue);
        event.setCapacity(capacity);
        event.setCreatedAt(now());
        return eventRepository.save(event);
    }

    @Transactional
    public void deleteEvent(int id) {
        if (!eventRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Event not found");
        }
        registrationRepository.deleteByEventId(id);
        eventRepository.deleteById(id);
    }

    // -----------------------------------------------------------------------
    // Students
    // -----------------------------------------------------------------------

    public List<Student> getAllStudents() {
        return studentRepository.findAllByOrderByIdDesc();
    }

    @Transactional
    public Student createStudent(StudentRequest req) {
        if (req == null || req.getName() == null || req.getName().trim().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "'name' is required");
        }
        if (req.getEmail() == null || req.getEmail().trim().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "'email' is required");
        }

        String name = req.getName().trim();
        String email = req.getEmail().trim().toLowerCase();

        if (studentRepository.findByEmail(email).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "A student with this email already exists");
        }

        Student student = new Student();
        student.setName(name);
        student.setEmail(email);
        student.setCreatedAt(now());
        return studentRepository.save(student);
    }

    // -----------------------------------------------------------------------
    // Registrations
    // -----------------------------------------------------------------------

    public List<RegistrationResponse> getRegistrations(Integer eventId) {
        if (eventId != null) {
            return registrationRepository.findByEventIdWithDetails(eventId);
        }
        return registrationRepository.findAllWithDetails();
    }

    @Transactional
    public Registration registerStudent(RegistrationRequest req) {
        if (req == null || req.getStudentName() == null || req.getStudentName().trim().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "'studentName' is required");
        }
        if (req.getEmail() == null || req.getEmail().trim().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "'email' is required");
        }
        if (req.getEventId() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "'eventId' is required");
        }

        String studentName = req.getStudentName().trim();
        String email = req.getEmail().trim().toLowerCase();
        int eventId = req.getEventId();

        Event event = findEventOrThrow(eventId);

        Student student = studentRepository.findByEmail(email).orElse(null);
        if (student != null &&
                registrationRepository.existsByStudentIdAndEventIdAndStatus(student.getId(), eventId, STATUS_ACTIVE)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Student (" + email + ") is already registered for this event.");
        }

        long registered = registrationRepository.countByEventIdAndStatus(eventId, STATUS_ACTIVE);
        int capacity = (event.getCapacity() != null) ? event.getCapacity() : 100;
        if (registered >= capacity) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Event is at full capacity (" + capacity + " seats)");
        }

        if (student == null) {
            student = new Student();
            student.setName(studentName);
            student.setEmail(email);
            student.setCreatedAt(now());
            student = studentRepository.save(student);
        }

        Registration reg = new Registration();
        reg.setStudentId(student.getId());
        reg.setEventId(eventId);
        reg.setRegisteredAt(now());
        reg.setStatus(STATUS_ACTIVE);
        return registrationRepository.save(reg);
    }

    @Transactional
    public void cancelRegistration(int id) {
        Registration reg = registrationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Registration not found"));
        reg.setStatus(STATUS_CANCELLED);
        registrationRepository.save(reg);
    }

    // -----------------------------------------------------------------------
    // Dashboard
    // -----------------------------------------------------------------------

    public DashboardResponse getDashboardStats() {
        long totalEvents = eventRepository.count();
        long totalStudents = studentRepository.count();
        long totalRegistrations = registrationRepository.countByStatus(STATUS_ACTIVE);
        List<Event> recentEvents = eventRepository.findTop5ByOrderByIdDesc();
        return new DashboardResponse(totalEvents, totalStudents, totalRegistrations, recentEvents);
    }

    private Event findEventOrThrow(int id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));
    }
}
