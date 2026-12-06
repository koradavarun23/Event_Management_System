package com.eventmgmt.dto;

import com.eventmgmt.model.Event;

/**
 * Event API response DTO including active registration counts.
 */
public class EventResponse {

    private Integer id;
    private String name;
    private String date;
    private String venue;
    private Integer capacity;
    private String createdAt;
    private long registeredCount;
    private long registered;

    public EventResponse() {}

    public static EventResponse from(Event event, long activeCount) {
        EventResponse dto = new EventResponse();
        dto.id = event.getId();
        dto.name = event.getName();
        dto.date = event.getDate();
        dto.venue = event.getVenue();
        dto.capacity = event.getCapacity();
        dto.createdAt = event.getCreatedAt();
        dto.registeredCount = activeCount;
        dto.registered = activeCount;
        return dto;
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getDate() { return date; }
    public String getVenue() { return venue; }
    public Integer getCapacity() { return capacity; }
    public String getCreatedAt() { return createdAt; }
    public long getRegisteredCount() { return registeredCount; }
    public long getRegistered() { return registered; }
}
