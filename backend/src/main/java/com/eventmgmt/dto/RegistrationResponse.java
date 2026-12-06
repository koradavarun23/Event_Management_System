package com.eventmgmt.dto;

/**
 * Registration API response DTO matching the frontend contract.
 */
public class RegistrationResponse {

    private Integer id;
    private Integer studentId;
    private String studentName;
    private String studentEmail;
    private String email;
    private Integer eventId;
    private String eventName;
    private String registeredAt;
    private String status;

    public RegistrationResponse(
            Integer id,
            Integer studentId,
            String studentName,
            String studentEmail,
            Integer eventId,
            String eventName,
            String registeredAt,
            String status) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.email = studentEmail;
        this.eventId = eventId;
        this.eventName = (eventName != null) ? eventName : ("Event #" + eventId);
        this.registeredAt = registeredAt;
        this.status = status;
    }

    public Integer getId() { return id; }
    public Integer getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getStudentEmail() { return studentEmail; }
    public String getEmail() { return email; }
    public Integer getEventId() { return eventId; }
    public String getEventName() { return eventName; }
    public String getRegisteredAt() { return registeredAt; }
    public String getStatus() { return status; }
}
