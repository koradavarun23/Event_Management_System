package com.eventmgmt.dto;

/**
 * Request payload for creating a student.
 */
public class StudentRequest {

    private String name;
    private String email;

    public String getName() { return name; }
    public String getEmail() { return email; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
}
