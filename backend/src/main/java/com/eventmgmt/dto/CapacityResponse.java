package com.eventmgmt.dto;

/**
 * Event capacity breakdown DTO for GET /api/events/{id}/capacity.
 */
public class CapacityResponse {

    private Integer eventId;
    private String eventName;
    private Integer total;
    private long registered;
    private long remaining;

    public CapacityResponse(Integer eventId, String eventName, Integer total, long registered) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.total = total;
        this.registered = registered;
        this.remaining = (total != null ? total : 0) - registered;
    }

    public Integer getEventId() { return eventId; }
    public String getEventName() { return eventName; }
    public Integer getTotal() { return total; }
    public long getRegistered() { return registered; }
    public long getRemaining() { return remaining; }
}
