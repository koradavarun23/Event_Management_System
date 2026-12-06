package com.eventmgmt.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA Entity mirroring the `registrations` table in SQLite.
 */
@Entity
@Table(name = "registrations")
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "student_id")
    private Integer studentId;

    @Column(name = "event_id")
    private Integer eventId;

    @Column(name = "registered_at")
    private String registeredAt;

    private String status = "active";

    public Integer getId() { return id; }
    public Integer getStudentId() { return studentId; }
    public Integer getEventId() { return eventId; }
    public String getRegisteredAt() { return registeredAt; }
    public String getStatus() { return status; }

    public void setId(Integer id) { this.id = id; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    public void setEventId(Integer eventId) { this.eventId = eventId; }
    public void setRegisteredAt(String registeredAt) { this.registeredAt = registeredAt; }
    public void setStatus(String status) { this.status = status; }
}
