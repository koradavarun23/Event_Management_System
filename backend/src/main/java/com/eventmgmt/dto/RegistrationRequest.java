package com.eventmgmt.dto;

/**
 * Request payload for registering a student for an event.
 */
public class RegistrationRequest {

    private String studentName;
    private String email;
    private Integer eventId;

    public String getStudentName() { return studentName; }
    public String getEmail() { return email; }
    public Integer getEventId() { return eventId; }

    public void setStudentName(String studentName) { this.studentName = studentName; }
    public void setEmail(String email) { this.email = email; }
    public void setEventId(Integer eventId) { this.eventId = eventId; }
}
