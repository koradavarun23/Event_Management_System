package com.eventmgmt.dto;

/**
 * Request payload for creating a new event.
 */
public class EventRequest {

    private String name;
    private String date;
    private String venue;
    private Integer capacity;

    public String getName() { return name; }
    public String getDate() { return date; }
    public String getVenue() { return venue; }
    public Integer getCapacity() { return capacity; }

    public void setName(String name) { this.name = name; }
    public void setDate(String date) { this.date = date; }
    public void setVenue(String venue) { this.venue = venue; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}
